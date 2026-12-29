package net.jxta.core.service.util.threads;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Callable instance which will execute the wrapped Callable on the
 * target ExecutorService instance when it executes, thereby forwarding
 * execution to the target ExecutorService.
 * 
 * @param <V> return type of the callable function
 */
public class ProxiedCallable<V>
        implements Callable<V> {
    
    /**
     * Wrapped executor service instance.
     */
    private final ExecutorService executor;
    private final Callable<V> callable;

    public ProxiedCallable(ExecutorService targetExecutor, Callable<V> targetCallable) {
        executor = targetExecutor;
        callable = targetCallable;
    }

    @Override
    public V call() throws Exception {
        Future<V> task = executor.submit(callable);
        try {
            return task.get();
        } catch (InterruptedException interrupted) {
            task.cancel(true);
            throw interrupted;
        }
    }
}
