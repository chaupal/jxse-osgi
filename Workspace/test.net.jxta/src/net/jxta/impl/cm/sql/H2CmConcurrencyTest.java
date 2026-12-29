package net.jxta.impl.cm.sql;

import org.junit.jupiter.api.*;

import java.io.IOException;

import net.jxta.impl.cm.AbstractCmConcurrencyTest;
import net.jxta.impl.cm.AdvertisementCache;
import net.jxta.impl.cm.sql.h2.H2AdvertisementCache;
import net.jxta.core.service.util.threads.TaskManager;


public class H2CmConcurrencyTest extends AbstractCmConcurrencyTest {
	
	@Override
    protected int operationsPerCache() {
        // Retain all eight concurrent workers. Use 1000 for the original load profile.
        return Integer.getInteger("jxse.h2.iterations", 100);
    }

    @Override
    protected AdvertisementCache createWrappedCache(String areaName, TaskManager taskManager) throws IOException {
         return new H2AdvertisementCache(testFileStore.toURI(), areaName, taskManager);
    }


}
