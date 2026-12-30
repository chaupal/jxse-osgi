package net.jxta.impl.cm;

import org.junit.jupiter.api.*;

import net.jxta.core.service.util.threads.TaskManager;

import java.io.IOException;

public class NioCmConcurrencyTest extends AbstractCmConcurrencyTest {

    @Override
    protected AdvertisementCache createWrappedCache(String areaName, TaskManager taskManager) throws IOException {
        return new NioAdvertisementCache(testFileStore.toURI(), areaName, taskManager);
    }
}
