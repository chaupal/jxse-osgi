/**
 * 
 */
package net.jxta.core.service.util.threads;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import net.jxta.core.logging.Logging;

/**
 * Decorator for Callable instances which will monitor how long it takes before the callable
 * is executed (the queue time), and how long it takes to execute. Some monitoring is done
 * in parallel with the task also, using a {@link LongTaskDetector}, to log warnings when
 * the task is taking an excessive amount of time to complete.
 * 
 * @author iain.mcginniss@onedrum.com
 */
class RunMetricsWrapper<T> implements Callable<T>, Runnable {
	
    private Callable<T> wrappedRunnable;
    Thread executorThread;

    private long startTime;
    private ScheduledExecutorService longTaskMonitor;
    private String wrappedType;

    public RunMetricsWrapper(ScheduledExecutorService longTaskMonitor, Callable<T> wrapped) {
        this.wrappedRunnable = wrapped;
        this.longTaskMonitor = longTaskMonitor;
        this.wrappedType = wrapped.getClass().getName();
    }

    public RunMetricsWrapper(ScheduledExecutorService longTaskMonitor, Runnable wrapped) {
        this(longTaskMonitor, Executors.callable(wrapped, null));
        this.wrappedType = wrapped.getClass().getName();
    }

    public T call() throws Exception {
        executorThread = Thread.currentThread();
        startTime = System.nanoTime();
        ScheduledFuture<?> monitor = null;
        try {
            monitor = longTaskMonitor.scheduleAtFixedRate(new LongTaskDetector(this),
                    Long.getLong("net.jxta.impl.util.threads.RunMetricsWrapper.delay", 1L),
                    Long.getLong("net.jxta.impl.util.threads.RunMetricsWrapper.interval", 20L),
                    TimeUnit.SECONDS);
        } catch (RejectedExecutionException stopped) {
            // Accepted work can start while the manager is shutting down.
            if (!longTaskMonitor.isShutdown()) {
                throw stopped;
            }
        }
        try {
            return wrappedRunnable.call();
        } finally {
            if (monitor != null) {
                monitor.cancel(false);
            }
            long elapsed = elapsedMillis();
            if (elapsed > 200 && Logging.SHOW_WARNING && SharedThreadPoolExecutor.LOG.isLoggable(Level.WARNING)) {
                SharedThreadPoolExecutor.LOG.log(Level.WARNING,
                        "task of type [{0}] took {1}ms to complete in the shared executor",
                        new Object[] { getWrappedType(), elapsed });
            }
        }
    }

    private long elapsedMillis() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
    }

    public Object getExecutionTime() {
        return elapsedMillis();
    }

    public String getWrappedType() {
        return wrappedType;
    }

    public Object getExecutorThreadName() {
        return executorThread.getName();
    }

    public StackTraceElement[] getStack() {
        return executorThread.getStackTrace();
    }

    @Override
    public void run() {
        try {
            call();
        } catch (RuntimeException failure) {
            throw failure;
        } catch (Exception failure) {
            throw new java.util.concurrent.CompletionException(failure);
        }
    }
}
