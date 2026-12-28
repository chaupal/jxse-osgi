package net.jxta.peergroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

/** Execution services shared by the members of a peer group. */
public interface ITaskManager {
    ExecutorService getExecutorService();
    ExecutorService getCachedExecutorService();
    ScheduledExecutorService getScheduledExecutorService();
    ScheduledExecutorService getLocalScheduledExecutorService(String serviceName);
    void shutdown();
}
