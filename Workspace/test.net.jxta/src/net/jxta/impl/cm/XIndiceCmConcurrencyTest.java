package net.jxta.impl.cm;

import org.junit.jupiter.api.*;

import net.jxta.core.service.util.threads.TaskManager;

import java.io.IOException;

@Disabled("Takes too long to run")
public class XIndiceCmConcurrencyTest extends AbstractCmConcurrencyTest {

    @Override
    protected AdvertisementCache createWrappedCache(String areaName, TaskManager taskManager) throws IOException {
        return new XIndiceAdvertisementCache(testFileStore.toURI(), areaName, taskManager);
    }
}
