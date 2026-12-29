package net.jxta.core.service.util.threads;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * Wrapping class offering a cached thread pool executor service - guards against termination
 * through the standard shutdown() and shutdownNow() methods, to allow for distribution to
 * untrusted code (typically from a refactor of timer usage or code which created it's own threads).
 * Additionally, will record some simple metrics on tasks submitted to the executor to report
 * on tasks which take an excessive amount of time to complete.
 */
public class CachedThreadExecutorService extends java.util.concurrent.AbstractExecutorService {

    private final ExecutorService cachedExecutorService;

    public CachedThreadExecutorService() {
        this(null);
    }

    public CachedThreadExecutorService(ThreadFactory inTF) {

        // Initialization
        cachedExecutorService = inTF == null
                ? Executors.newCachedThreadPool() : Executors.newCachedThreadPool(inTF);
    }

    public void shutdown() {
        throw new IllegalStateException("shutdown cannot be called on a shared thread pool executor");
    }
	
    public void shutdownShared() {
        cachedExecutorService.shutdown();
    }
	
    public List<Runnable> shutdownNow() {
        throw new IllegalStateException("shutdown cannot be called on a shared thread pool executor");
    }

    public void shutdownNowShared() {
        cachedExecutorService.shutdownNow();
    }

    public void execute(Runnable command) {
        cachedExecutorService.execute(command);
    }

    public boolean isShutdown() {
        return cachedExecutorService.isShutdown();
    }

    public boolean isTerminated() {
        return cachedExecutorService.isTerminated();
    }

    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        return cachedExecutorService.awaitTermination(timeout, unit);
    }
}
