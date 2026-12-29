package net.jxta.core.service.util.threads;

import java.io.Closeable;
import java.util.concurrent.AbstractExecutorService;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * ScheduledExecutorService implementation which performs the scheduling of
 * the tasks but then uses another ExecutorService implementation to actually
 * execute tasks.  This allows for small, purpose-driven scheduled executors
 * to be created which then delegate to the more common application-level
 * thread pools.
 * 
 */
public class ProxiedScheduledExecutorService extends AbstractExecutorService
        implements ScheduledExecutorService, Closeable {
    
    /**
     * ScheduledExecutorService instance used for task scheduling.
     */
    private final ScheduledExecutorService schedExec;
    
    /**
     * ExecutorService used when we actually need to execute a task.
     */
    private final ExecutorService targetExec;
    
    /**
     * Flag indicating whether or not shutdown commands should be forwarded
     * on to the wrapped ScheduledExecutorService instance.
     */
    private final boolean forwardShutdown;

    ///////////////////////////////////////////////////////////////////////////
    // Constructors:
    
    /**
     * Creates a scheduled executor service which executes all tasks on the
     * specified executor service.  This form creates an internal single
     * thread scheduled executor for scheduling purposes.
     * 
     * @param targetExecutor executor service instance to use for task
     *  execution
     */
    public ProxiedScheduledExecutorService(final String name,
            final ExecutorService targetExecutor) {
        this(localTimer(name),
                targetExecutor, true);
    }
    
    /**
     * Creates a scheduled executor service which executes all tasks on the
     * specified executor service.  This form creates uses the provided
     * scheduled executor service instance for scheduling operations but
     * prevents the shutdown commands from impacting the underlying
     * scheduled executor service instance.
     * 
     * @param schedExecutor scheduled executor service instance to use for
     *  scheduling tasks
     * @param targetExecutor executor service instance to use for task
     *  execution
     */
    public ProxiedScheduledExecutorService(
            final ScheduledExecutorService schedExecutor,
            final ExecutorService targetExecutor) {
        this(schedExecutor, targetExecutor, false);
    }
    
    /**
     * Creates a scheduled executor service which executes all tasks on the
     * specified executor service.  This form creates uses the provided
     * scheduled executor service instance for scheduling operations but
     * prevents the shutdown commands from impacting the underlying
     * scheduled executor service instance.
     * 
     * @param schedExecutor scheduled executor service instance to use for
     *  scheduling tasks
     * @param targetExecutor executor service instance to use for task
     *  execution
     * @param forwardShutdownCommands flag indicating whether or not the
     *  shutdown commands should impact the underlying scheduled executor
     *  service instance.  <code>true</code> if a call to
     *  <code>shutdown()</code> or <code>shutdownNow()</code> should result
     *  in the corresponding methods of the wrapped scheduled executor service
     *  instance being called, <code>false</code> otherwise.
     */
    public ProxiedScheduledExecutorService(
            final ScheduledExecutorService schedExecutor,
            final ExecutorService targetExecutor,
            final boolean forwardShutdownCommands) {
        schedExec = schedExecutor;
        targetExec = targetExecutor;
        forwardShutdown = forwardShutdownCommands;
    }
    
    ///////////////////////////////////////////////////////////////////////////
    // ScheduledExecutorService interface methods:
    
    /**
     * {@inheritDoc}
     * 
     * This implementation wraps the provided Runnable in a proxy object which
     * then forwards the execution on to the target executor service instance
     * for execution.
     */
    public ScheduledFuture<?> schedule(
            final Runnable command,
            final long delay,
            final TimeUnit unit) {
        return schedule(Executors.callable(command, null), delay, unit);
    }

    private static ScheduledExecutorService localTimer(String name) {
        ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(1, new NamedThreadFactory(name + "-Local"));
        timer.setRemoveOnCancelPolicy(true);
        timer.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
        return timer;
    }

    @Override
    public <V> ScheduledFuture<V> schedule(Callable<V> callable, long delay, TimeUnit unit) {
        // Construct the worker future before scheduling, even for zero delay.
        FutureTask<V> worker = new FutureTask<>(callable);
        ScheduledFuture<V> dispatch = schedExec.schedule(() -> {
            targetExec.execute(worker);
            return null;
        }, delay, unit);
        return new ProxiedScheduledFuture<>(dispatch, worker);
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation wraps the provided Runnable in a proxy object which
     * then forwards the execution on to the target executor service instance
     * for execution.
     */
    public ScheduledFuture<?> scheduleAtFixedRate(
            final Runnable command,
            final long initialDelay,
            final long period,
            final TimeUnit unit) {
        ProxiedRunnable proxy = new ProxiedRunnable(targetExec, command);
        return schedExec.scheduleAtFixedRate(
                proxy, initialDelay, period, unit);
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation wraps the provided Runnable in a proxy object which
     * then forwards the execution on to the target executor service instance
     * for execution.
     */
    public ScheduledFuture<?> scheduleWithFixedDelay(
            final Runnable command,
            final long initialDelay,
            final long delay,
            final TimeUnit unit) {
        ProxiedRunnable proxy = new ProxiedRunnable(targetExec, command);
        return schedExec.scheduleWithFixedDelay(
                proxy, initialDelay, delay, unit);
    }

    ///////////////////////////////////////////////////////////////////////////
    // ExecutorService interface methods:
    
    /**
     * {@inheritDoc}
     * 
     * This implementation will call <code>shutdown()</code> on the wrapped
     * ScheduledExecutorService if requested during construction.  Otherwise,
     * it does nothing.
     */
    public void shutdown() {
        if (forwardShutdown) {
            schedExec.shutdown();
        }
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation will call <code>shutdownNow()</code> on the wrapped
     * ScheduledExecutorService if requested during construction.  Otherwise,
     * it always do nothing and return an empty list.
     */
    public List<Runnable> shutdownNow() {
        if (forwardShutdown) {
            List<Runnable> pending = schedExec.shutdownNow();
            for (Runnable task : pending) {
                if (task instanceof Future<?>) {
                    ((Future<?>) task).cancel(false);
                }
            }
            return pending;
        } else {
            return Collections.emptyList();
        }
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation is equivalent to calling <code>isShutdown()</code>
     * on the wrapped ScheduledExecutorService.
     */
    public boolean isShutdown() {
        return schedExec.isShutdown();
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation is equivalent to calling <code>isShutdown()</code>
     * on the wrapped ScheduledExecutorService.
     */
    public boolean isTerminated() {
        return schedExec.isTerminated();
    }

    /**
     * {@inheritDoc}
     * 
     * This implementation is equivalent to calling <code>isShutdown()</code>
     * on the wrapped ScheduledExecutorService.
     * 
     * @throws InterruptedException if interrupted while waiting
     */
    public boolean awaitTermination(
            final long timeout,
            final TimeUnit unit)
            throws InterruptedException {
        return schedExec.awaitTermination(timeout, unit);
    }

    // AbstractExecutorService routes submit, invokeAny and invokeAll through execute.
    @Override
    public void execute(Runnable command) {
        if (isShutdown()) {
            throw new RejectedExecutionException("Local scheduler is shut down");
        }
        targetExec.execute(command);
    }

    @Override
    public void close() {
        shutdownNow();
    }
}
