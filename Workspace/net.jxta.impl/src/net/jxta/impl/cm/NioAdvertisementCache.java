package net.jxta.impl.cm;

import java.io.*;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.jxta.core.logging.Logging;
import net.jxta.core.service.util.TimeUtils;
import net.jxta.document.*;
import net.jxta.impl.util.JxtaHash;
import net.jxta.peergroup.ITaskManager;
import net.jxta.protocol.SrdiMessage.Entry;

/** One atomically published file per record. Searchable metadata is held in memory. */
public final class NioAdvertisementCache extends AbstractAdvertisementCache {
    private static final int MAGIC = 0x4a584301;
    private final Map<String, Map<String, Item>> folders = new HashMap<>();
    private final Map<String, List<Entry>> deltas = new HashMap<>();
    // Avoid reopening small advertisements on every discovery query.
    // At most 2 MiB of payload per area, evicted in least-recently-used order.
    private final Map<Path,byte[]> recent = new LinkedHashMap<Path,byte[]>(128, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Path,byte[]> eldest) {
            return size() > 512;
        }
    };
    private final FileChannel lock;
    private final ScheduledFuture<?> cleanup;
    private Path directory;
    private boolean tracking;

    private static class Item {
        final Path path;
        final long end, expiration;
        final Map<String,String> fields;
        final long offset;

        Item(Path path, long end, long expiration, Map<String,String> fields, long offset) {
            this.path = path;
            this.end = end;
            this.expiration = expiration;
            this.fields = fields;
            this.offset = offset;
        }

        long remaining() { return TimeUtils.toRelativeTimeMillis(end); }

        byte[] read() throws IOException {
            try (FileInputStream file = new FileInputStream(path.toFile())) {
                file.getChannel().position(offset);
                DataInputStream in = new DataInputStream(file);
                int length = in.readInt();
                if (length < 0 || length != file.getChannel().size() - offset - 4)
                    throw new IOException("Invalid cache record " + path);
                byte[] bytes = new byte[length];
                in.readFully(bytes);
                return bytes;
            }
        }

        void append(List<Entry> entries, long lifetime) {
            fields.forEach((name, value) -> entries.add(new Entry(name, value, lifetime)));
        }
    }

    private InputStream open(Item item) throws IOException {
        byte[] bytes = recent.get(item.path);
        if (bytes == null) {
            bytes = item.read();
            if (bytes.length <= 4096) recent.put(item.path, bytes);
        }
        return new ByteArrayInputStream(bytes);
    }

    interface Importer {
        void migrate(Path table, NioAdvertisementCache cache) throws Exception;
    }

    public NioAdvertisementCache(URI root, String area, ITaskManager tasks) throws IOException {
        this(root, area, tasks, 0, false);
    }

    public NioAdvertisementCache(URI root, String area, ITaskManager tasks, long interval,
                                 boolean track) throws IOException {
        Path base = Paths.get(root).resolve("cm").normalize();
        Path folder = base.resolve(area).normalize();
        if (!folder.startsWith(base)) throw new IOException("Invalid cache area " + area);
        Files.createDirectories(folder);
        lock = FileChannel.open(folder.resolve("nio.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            try {
                if (lock.tryLock() == null) throw new IOException("Cache in use " + folder);
            } catch (OverlappingFileLockException e) {
                throw new IOException("Cache in use " + folder, e);
            }
            Path target = folder.resolve("nio-v1");
            Path table = folder.resolve("advertisements.tbl");
            if (Files.notExists(target) && !Files.notExists(table)) {
                directory = Files.createTempDirectory(folder, "migration-");
                try {
                    Class.forName("net.jxta.impl.cm.XIndiceCacheImporter").asSubclass(Importer.class)
                        .getDeclaredConstructor().newInstance().migrate(table, this);
                    Files.move(directory, target, StandardCopyOption.ATOMIC_MOVE);
                } catch (Exception e) {
                    throw new IOException("Cannot import " + table + ". Check net.jxta.legacy and cache integrity.", e);
                } finally {
                    folders.clear();
                    if (Files.exists(directory)) {
                        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory)) {
                            for (Path file : files) Files.delete(file);
                        }
                        Files.delete(directory);
                    }
                }
            }
            directory = Files.createDirectories(target);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.rec")) {
                for (Path file : files) load(file);
            }
            tracking = track;
            long delay = interval > 0 ? interval : TimeUnit.HOURS.toMillis(1);
            cleanup = tasks.getScheduledExecutorService().scheduleWithFixedDelay(() -> {
                try { garbageCollect(); }
                catch (IOException e) {
                    Logging.logCheckedWarning(Logging.getLogger(getClass().getName()), "Cache cleanup failed", e);
                }
            }, delay, delay, TimeUnit.MILLISECONDS);
        } catch (IOException | RuntimeException | Error failure) {
            lock.close();
            throw failure;
        }
    }

    private void load(Path path) throws IOException {
        try (FileInputStream file = new FileInputStream(path.toFile())) {
            DataInputStream in = new DataInputStream(file);
            if (in.readInt() != MAGIC) throw new IOException("Invalid cache header " + path);
            String dn = in.readUTF(), fn = in.readUTF();
            long end = in.readLong(), expiration = in.readLong();
            Map<String,String> fields = new HashMap<>();
            int count = in.readInt();
            if (count < 0) throw new IOException("Invalid index " + path);
            for (int i = 0; i < count; i++) fields.put(in.readUTF(), in.readUTF());
            long offset = file.getChannel().position();
            if (in.readInt() != file.getChannel().size() - offset - 4)
                throw new IOException("Truncated cache record " + path);
            Item item = new Item(path, end, expiration, fields, offset);
            if (folders.computeIfAbsent(dn, k -> new LinkedHashMap<>()).put(fn, item) != null)
                throw new IOException("Duplicate record " + path);
        }
    }

    public static String createTmpName(StructuredTextDocument<?> doc) {
        try {
            StringWriter out = new StringWriter();
            doc.sendToWriter(out);
            return "cm" + new JxtaHash(out.toString()).getDigestInteger().abs().toString(16);
        } catch (IOException e) {
            throw new IllegalStateException("Could not generate name from document", e);
        }
    }

    @Override
    public synchronized void save(String dn, String fn, Advertisement adv, long life, long exp) throws IOException {
        XMLDocument<?> doc = (XMLDocument<?>) adv.getSignedDocument();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        doc.sendToStream(bytes);
        save(dn, fn, bytes.toByteArray(), life, exp, CacheUtils.getIndexfields(adv.getIndexFields(), doc));
    }

    @Override
    public synchronized void save(String dn, String fn, byte[] bytes, long life, long exp) throws IOException {
        save(dn, fn, bytes, life, exp, Collections.emptyMap());
    }

    private void save(String dn, String fn, byte[] bytes, long life, long exp, Map<String,String> fields)
            throws IOException {
        if (life <= 0 || exp < 0) throw new IllegalArgumentException("Bad expiration or lifetime.");
        Item old = folder(dn).get(fn);
        long end = TimeUtils.toAbsoluteTimeMillis(life);
        if (old != null) end = Math.max(end, old.end);
        store(dn, fn, bytes, end, Math.min(exp, life), fields);
    }

    void store(String dn, String fn, byte[] bytes, long end, long exp, Map<String,String> fields)
            throws IOException {
        if (!lock.isOpen()) throw new IOException("Cache stopped");
        Map<String,Item> items = folders.computeIfAbsent(dn, k -> new LinkedHashMap<>());
        Item old = items.get(fn);
        Path path = old == null ? directory.resolve(UUID.randomUUID() + ".rec") : old.path;
        Path tmp = Files.createTempFile(directory, "write-", ".tmp");
        int offset;
        try {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))) {
                out.writeInt(MAGIC);
                out.writeUTF(dn);
                out.writeUTF(fn);
                out.writeLong(end);
                out.writeLong(exp);
                out.writeInt(fields.size());
                for (Map.Entry<String,String> field : fields.entrySet()) {
                    out.writeUTF(field.getKey());
                    out.writeUTF(field.getValue());
                }
                offset = out.size();
                out.writeInt(bytes.length);
                out.write(bytes);
            }
            Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
        Item item = new Item(path, end, exp, fields, offset);
        items.put(fn, item);
        recent.remove(path);
        if (tracking && exp > 0) item.append(deltas.computeIfAbsent(dn, k -> new ArrayList<>()), item.remaining());
    }

    private Map<String,Item> folder(String dn) {
        return folders.getOrDefault(dn, Collections.emptyMap());
    }

    @Override
    public synchronized long getLifetime(String dn, String fn) {
        Item item = folder(dn).get(fn);
        return item == null ? -1 : item.remaining();
    }

    @Override
    public synchronized long getExpirationtime(String dn, String fn) {
        Item item = folder(dn).get(fn);
        return item == null ? -1 : Math.max(-1, Math.min(item.remaining(), item.expiration));
    }

    @Override
    public synchronized InputStream getInputStream(String dn, String fn) throws IOException {
        Item item = folder(dn).get(fn);
        return item == null || item.remaining() <= 0 ? null : open(item);
    }

    @Override
    public synchronized void remove(String dn, String fn) throws IOException {
        Item item = folder(dn).get(fn);
        if (item == null) return;
        Files.delete(item.path);
        recent.remove(item.path);
        folder(dn).remove(fn);
        if (tracking && item.expiration > 0 && item.remaining() > 0)
            item.append(deltas.computeIfAbsent(dn, k -> new ArrayList<>()), 0);
    }

    @Override
    public synchronized List<InputStream> getRecords(String dn, int limit, List<Long> times, boolean purge)
            throws IOException {
        if (purge) purge(folder(dn));
        return search(dn, null, null, limit, times);
    }

    private static boolean matches(String field, String query) {
        if (field == null) return false;
        if (query == null || query.equals("*")) return true;
        String s = field.toLowerCase(Locale.ROOT), q = query.toLowerCase(Locale.ROOT);
        if (q.startsWith("*"))
            return q.endsWith("*") ? s.contains(q.substring(1, q.length()-1)) : s.endsWith(q.substring(1));
        return q.endsWith("*") ? s.startsWith(q.substring(0, q.length()-1)) : s.equals(q);
    }

    @Override
    public synchronized List<InputStream> search(String dn, String attr, String query, int limit, List<Long> times)
            throws IOException {
        List<InputStream> result = new ArrayList<>();
        if (times != null) times.clear();
        for (Item item : folder(dn).values()) {
            if (result.size() >= limit) break;
            long life = item.remaining();
            if (life <= 0 || (attr != null && !matches(item.fields.get(attr), query))) continue;
            result.add(open(item));
            if (times != null) times.add(Math.min(life, item.expiration));
        }
        return result;
    }

    @Override
    public synchronized List<Entry> getEntries(String dn, boolean clear) {
        List<Entry> result = new ArrayList<>();
        for (Item item : folder(dn).values()) {
            long life = item.remaining();
            if (life > 0) item.append(result, life);
        }
        if (clear) deltas.remove(dn);
        return result;
    }

    @Override
    public synchronized List<Entry> getDeltas(String dn) {
        List<Entry> result = deltas.remove(dn);
        return result == null ? new ArrayList<>() : result;
    }

    @Override
    public synchronized void setTrackDeltas(boolean enabled) {
        tracking = enabled;
        if (!enabled) deltas.clear();
    }

    private void purge(Map<String,Item> items) throws IOException {
        Iterator<Item> it = items.values().iterator();
        while (it.hasNext()) {
            Item item = it.next();
            if (item.remaining() <= 0) {
                Files.delete(item.path);
                recent.remove(item.path);
                it.remove();
            }
        }
    }

    @Override
    public synchronized void garbageCollect() throws IOException {
        for (Map<String,Item> items : folders.values()) purge(items);
    }

    @Override
    public synchronized void stop() throws IOException {
        cleanup.cancel(false);
        recent.clear();
        folders.clear();
        deltas.clear();
        lock.close();
    }
}
