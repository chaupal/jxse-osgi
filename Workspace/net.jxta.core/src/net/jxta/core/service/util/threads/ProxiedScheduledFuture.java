package net.jxta.core.service.util.threads;

import java.util.concurrent.Delayed;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Tracks both timer dispatch and completion on the shared worker pool.
 */
public class ProxiedScheduledFuture<V>
        implements ScheduledFuture<V> {
    private final ScheduledFuture<V> dispatch;
    private final Future<V> worker;

    public ProxiedScheduledFuture(ScheduledFuture<V> proxyFuture) {
        this(proxyFuture, null);
    }

    ProxiedScheduledFuture(ScheduledFuture<V> proxyFuture, Future<V> worker) {
        this.dispatch = proxyFuture;
        this.worker = worker;
    }

    @Override
    public long getDelay(TimeUnit unit) {
        return dispatch.getDelay(unit);
    }

    @Override
    public int compareTo(Delayed other) {
        return other == this ? 0 : dispatch.compareTo(other);
    }

    @Override
    public boolean cancel(boolean interrupt) {
        if (worker == null) {
            return dispatch.cancel(interrupt);
        }
        if (isDone() || !worker.cancel(interrupt)) {
            return false;
        }
        dispatch.cancel(false);
        return true;
    }

    @Override
    public boolean isCancelled() {
        return dispatch.isCancelled() || (worker != null && worker.isCancelled());
    }

    @Override
    public boolean isDone() {
        if (!dispatch.isDone()) {
            return false;
        }
        if (worker == null || dispatch.isCancelled() || worker.isDone()) {
            return true;
        }
        // A rejected dispatch never starts the worker.
        try {
            dispatch.get();
            return false;
        } catch (ExecutionException failed) {
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public V get() throws InterruptedException, ExecutionException {
        V result = dispatch.get();
        return worker == null ? result : worker.get();
    }

    @Override
    public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        long start = System.nanoTime();
        V result = dispatch.get(timeout, unit);
        long remaining = Math.max(0L, unit.toNanos(timeout)) - (System.nanoTime() - start);
        return worker == null ? result : worker.get(Math.max(0, remaining), TimeUnit.NANOSECONDS);
    }
}
