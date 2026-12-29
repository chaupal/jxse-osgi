package net.jxta.impl.cm;

import org.junit.jupiter.api.*;

import net.jxta.core.service.util.threads.TaskManager;

import static org.junit.jupiter.api.Assertions.*;


import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public abstract class AbstractCmConcurrencyTest {

    private static final int NUM_CACHES = 8;
    protected int operationsPerCache() {
        return 1000;
    }

    protected TaskManager taskManager;

    @org.junit.jupiter.api.io.TempDir
    public java.io.File testFileStore;

    @BeforeEach
    public void initTaskManager() {
        taskManager = new TaskManager();
    }

    @AfterEach
    public void shutdownTaskManager() {
        taskManager.shutdown();
    }

    @Test
    @org.junit.jupiter.api.Timeout(240)
    public void testConcurrentSafety_randomLoad() throws Exception {

        CacheManager[] caches = new CacheManager[NUM_CACHES];
        for(int i=0; i < caches.length; i++) {
            caches[i] = new CacheManager(createWrappedCache("testArea"+i, taskManager));

            System.out.println("Seeding cache " + i);
            seedCache(caches[i]);
        }

        CountDownLatch completionLatch = new CountDownLatch(NUM_CACHES);

        System.out.println("Starting random testers");
        CmRandomLoadTester[] testers = new CmRandomLoadTester[NUM_CACHES];
        for(int i=0; i < testers.length; i++) {
            testers[i] = new CmRandomLoadTester(caches[i], operationsPerCache(), completionLatch);
            new Thread(testers[i]).start();
        }

        System.out.println("Awaiting completion");
        completionLatch.await();

        for(int i=0; i < testers.length; i++) {
            assertTrue(testers[i].isSuccessful(), "Tester " + i + " failed");
        }

        for(int i=0; i < caches.length; i++) {
            caches[i].stop();
        }

        System.out.println("Complete");
    }

    private void seedCache(CacheManager cm) throws IOException {
        for(int i=0; i < operationsPerCache(); i++) {
            cm.save(Double.toString(Math.random()), Double.toString(Math.random()), new byte[1024], Long.MAX_VALUE, Long.MAX_VALUE);
        }
    }

    protected abstract AdvertisementCache createWrappedCache(String string, TaskManager taskManager) throws IOException;

}
