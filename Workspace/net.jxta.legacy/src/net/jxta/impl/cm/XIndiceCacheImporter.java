package net.jxta.impl.cm;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.jxta.core.service.util.TimeUtils;
import net.jxta.document.*;
import net.jxta.impl.xindice.core.data.Record;
import net.jxta.impl.xindice.core.data.RecordSet;
import net.jxta.impl.xindice.core.filer.BTreeFiler;

/** Reads a private copy because the legacy filer opens tables for writing. */
@Deprecated
public final class XIndiceCacheImporter implements NioAdvertisementCache.Importer {
    @Override
    public void migrate(Path table, NioAdvertisementCache cache) throws Exception {
        Path copy = Files.createTempDirectory(table.getParent(), "legacy-");
        Path file = copy.resolve("advertisements.tbl");
        try {
            Files.copy(table, file);
            BTreeFiler db = new BTreeFiler();
            db.setSync(false);
            db.setLocation(copy.toString(), "advertisements");
            try {
                if (!db.open()) throw new IOException("Cannot read " + table);
                RecordSet records = db.getRecordSet();
                long count = 0;
                while (records.hasMoreRecords()) {
                    Record record = records.getNextRecord();
                    count++;
                    long end = (Long) record.getMetaData(Record.LIFETIME);
                    if (TimeUtils.toRelativeTimeMillis(end) <= 0) continue;
                    String key = record.getKey().toString();
                    int separator = key.indexOf('/');
                    if (separator < 0) throw new IOException("Invalid legacy key " + key);
                    byte[] data = record.getValue().getData();
                    cache.store(key.substring(0, separator), key.substring(separator + 1), data,
                            end, (Long) record.getMetaData(Record.EXPIRATION), fields(data));
                }
                if (count != db.getRecordCount()) throw new IOException("Incomplete legacy table " + table);
            } finally {
                db.close();
            }
        } finally {
            Files.deleteIfExists(file);
            Files.delete(copy);
        }
    }

    private static Map<String,String> fields(byte[] bytes) {
        try {
            XMLDocument<?> doc = (XMLDocument<?>) StructuredDocumentFactory.newStructuredDocument(
                    MimeMediaType.XMLUTF8, new ByteArrayInputStream(bytes));
            Advertisement adv = AdvertisementFactory.newAdvertisement(doc);
            return CacheUtils.getIndexfields(adv.getIndexFields(), doc);
        } catch (IOException | RuntimeException e) {
            // Binary records and unregistered advertisement types remain accessible by key.
            return Collections.emptyMap();
        }
    }
}
