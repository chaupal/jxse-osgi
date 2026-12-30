package net.jxta.impl.cm;

import java.io.IOException;
import net.jxta.document.AdvertisementFactory;
import net.jxta.id.IDFactory;
import net.jxta.peergroup.PeerGroupID;
import net.jxta.protocol.PeerAdvertisement;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import net.jxta.core.service.util.threads.TaskManager;

@SuppressWarnings("deprecation")
class CacheMigrationTest {
    @TempDir Path root;
    private final TaskManager tasks = new TaskManager();

    @AfterEach void shutdown() { tasks.shutdown(); }

    private NioAdvertisementCache open() throws IOException {
        return new NioAdvertisementCache(root.toUri(), "area", tasks);
    }

    @Test void migrateOnce() throws Exception {
        XIndiceAdvertisementCache old = new XIndiceAdvertisementCache(root.toUri(), "area", tasks);
        try {
            PeerGroupID group = IDFactory.newPeerGroupID();
            PeerAdvertisement adv = (PeerAdvertisement)
                    AdvertisementFactory.newAdvertisement(PeerAdvertisement.getAdvertisementType());
            adv.setPeerGroupID(group);
            adv.setPeerID(IDFactory.newPeerID(group));
            adv.setName("Cache test peer");
            old.save("Peers", "old", adv, Long.MAX_VALUE, 70000);
            old.save("Raw", "file/key", new byte[]{42}, Long.MAX_VALUE, 1234);
        } finally { old.stop(); }
        Path table = root.resolve("cm/area/advertisements.tbl");
        byte[] before = Files.readAllBytes(table);
        NioAdvertisementCache cache = open();
        try {
            assertEquals(1, cache.search("Peers", "Name", "*test*", 5, null).size());
            assertEquals(70000, cache.getExpirationtime("Peers", "old"));
            assertEquals(42, cache.getInputStream("Raw", "file/key").read());
            assertEquals(1234, cache.getExpirationtime("Raw", "file/key"));
            assertThrows(IOException.class, this::open);
            cache.remove("Raw", "file/key");
            cache.save("Raw", "../key", new byte[]{11}, Long.MAX_VALUE, 0);
        } finally { cache.stop(); }
        cache = open();
        try {
            assertNull(cache.getInputStream("Raw", "file/key"));
            assertEquals(11, cache.getInputStream("Raw", "../key").read());
            assertArrayEquals(before, Files.readAllBytes(table));
        } finally { cache.stop(); }
    }

    @Test void repeatedReadsFollowReplacementAndRemoval() throws Exception {
        NioAdvertisementCache cache = open();
        try {
            cache.save("Raw", "key", new byte[]{1}, Long.MAX_VALUE, 0);
            assertEquals(1, cache.getInputStream("Raw", "key").read());
            cache.save("Raw", "key", new byte[]{2}, Long.MAX_VALUE, 0);
            assertEquals(2, cache.getInputStream("Raw", "key").read());
            cache.remove("Raw", "key");
            assertNull(cache.getInputStream("Raw", "key"));
        } finally { cache.stop(); }
    }

    @Test void failedImportDoesNotPublish() throws Exception {
        Path area = Files.createDirectories(root.resolve("cm/area"));
        Path table = area.resolve("advertisements.tbl");
        Files.write(table, new byte[]{1});
        assertThrows(IOException.class, this::open);
        assertFalse(Files.exists(area.resolve("nio-v1")));
        assertEquals(1, Files.size(table));
        Files.delete(table);
        open().stop();
    }
}
