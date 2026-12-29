package net.jxta.impl.util.threads;

import org.junit.jupiter.api.*;

import net.jxta.core.service.util.threads.TaskManager;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.jxta.core.service.util.threads.CachedThreadExecutorService;
import net.jxta.core.service.util.threads.ProxiedScheduledExecutorService;
import net.jxta.core.service.util.threads.ProxiedCallable;
import net.jxta.core.service.util.threads.SharedScheduledThreadPoolExecutor;
import net.jxta.core.service.util.threads.SelfCancellingTask;

import java.util.Properties;


public class TaskManagerTest {

    private Properties oldProperties;
	
	@BeforeEach
	public void setUp() throws Exception {
		oldProperties = (Properties) System.getProperties().clone();
	    
		System.clearProperty(TaskManager.CORE_POOL_SIZE_SYSPROP);
		System.clearProperty(TaskManager.SCHEDULED_POOL_SIZE_SYSPROP);
		System.clearProperty(TaskManager.IDLE_THREAD_TIMEOUT_SYSPROP);
		System.clearProperty(TaskManager.MAX_WORKER_POOL_SIZE_SYSPROP);
	}
	
	@AfterEach
	public void tearDown() throws Exception {
	    System.setProperties(oldProperties);
	}
	
	private void setSysProp(String property, String value) {
		if(value != null) {
			System.setProperty(property, value);
		} else {
			System.clearProperty(property);
		}
	}

	@Test
	public void testCorePoolSize_hasDefault() {
		assertEquals(TaskManager.DEFAULT_CORE_POOL_SIZE, TaskManager.getCorePoolSize(null));
	}
	
	@Test
	public void testCorePoolSize_usesSysProp() {
		setSysProp(TaskManager.CORE_POOL_SIZE_SYSPROP, "100");
		assertEquals(100, TaskManager.getCorePoolSize(null));
	}
	
	@Test
	public void testCorePoolSize_specifiedAsParam() {
	    assertEquals(5, TaskManager.getCorePoolSize(5));
	}
	
	@Test
	public void testCorePoolSize_specifiedAsParam_minimumEnforced() {
	    assertEquals(0, TaskManager.getCorePoolSize(-2));
	}

	@Test
	public void testCorePoolSize_hasMinimum_handlesNegativeNumbers() {
		setSysProp(TaskManager.CORE_POOL_SIZE_SYSPROP, "-4");
		assertEquals(0, TaskManager.getCorePoolSize(null));
	}
	
	@Test
	public void testScheduledPoolSize_usesSysProp() {
		setSysProp(TaskManager.SCHEDULED_POOL_SIZE_SYSPROP, "100");
		assertEquals(100, TaskManager.getScheduledPoolSize(null));
	}
	
	@Test
	public void testScheduledPoolSize_hasMinimum_handlesNegativeNumbers() {
		setSysProp(TaskManager.SCHEDULED_POOL_SIZE_SYSPROP, "-4");
		assertEquals(1, TaskManager.getScheduledPoolSize(null));
	}
	
	@Test
	public void testScheduledPoolSize_hasMinimum_handlesZero() {
		setSysProp(TaskManager.SCHEDULED_POOL_SIZE_SYSPROP, "0");
		assertEquals(1, TaskManager.getScheduledPoolSize(null));
	}
	
	@Test
	public void testScheduledPoolSize_specifiedAsParameter() {
	    assertEquals(13, TaskManager.getScheduledPoolSize(13));
	}
	
	@Test
	public void testScheduledPoolSize_specifiedAsParameter_hasMinimum() {
	    assertEquals(1, TaskManager.getScheduledPoolSize(0));
	}
	
	@Test
	public void testIdleThreadTimeout_hasDefault() {
	    assertEquals(TaskManager.DEFAULT_IDLE_THREAD_TIMEOUT, TaskManager.getIdleThreadTimeout(null));
	}
	
	@Test
	public void testIdleThreadTimeout_usesSysProp() {
	    setSysProp(TaskManager.IDLE_THREAD_TIMEOUT_SYSPROP, "100");
	    assertEquals(100, TaskManager.getIdleThreadTimeout(null));
	}
	
	@Test
	public void testIdleThreadTimeout_hasMinimum() {
	    setSysProp(TaskManager.IDLE_THREAD_TIMEOUT_SYSPROP, "-1");
	    assertEquals(0, TaskManager.getIdleThreadTimeout(null));
	}
	
	@Test
	public void testIdleThreadTimeout_specifiedAsParameter() {
	    assertEquals(5, TaskManager.getIdleThreadTimeout(5));
	}
	
	@Test
	public void testIdleThreadTimeout_specifiedAsParameter_minimumEnforced() {
	    assertEquals(0, TaskManager.getIdleThreadTimeout(-1));
	}
	
	@Test
	public void testMaxWorkerPoolSize_hasDefault() {
        assertEquals(TaskManager.DEFAULT_MAX_WORKER_POOL_SIZE, TaskManager.getMaxWorkerPoolSize(0, null));
    }
    
	@Test
    public void testMaxWorkerPoolSize_usesSysProp() {
        setSysProp(TaskManager.MAX_WORKER_POOL_SIZE_SYSPROP, "100");
        assertEquals(100, TaskManager.getMaxWorkerPoolSize(5, null));
    }
    
	@Test
    public void testMaxWorkerPoolSize_hasMinimum() {
        setSysProp(TaskManager.MAX_WORKER_POOL_SIZE_SYSPROP, "0");
        assertEquals(1, TaskManager.getMaxWorkerPoolSize(0, null));
    }
    
	@Test
    public void testMaxWorkerPoolSize_specifiedAsParameter() {
        assertEquals(5, TaskManager.getMaxWorkerPoolSize(0, 5));
    }
    
	@Test
    public void testMaxWorkerPoolSize_specifiedAsParameter_minimumEnforced() {
        assertEquals(1, TaskManager.getMaxWorkerPoolSize(0, 0));
    }
    
	@Test
    public void testMaxWorkerPoolSize_specifiedAsParameter_greaterThanCorePoolSize() {
        assertEquals(5, TaskManager.getMaxWorkerPoolSize(5, 3));
    }
    
    @Test
    public void testShutdownTwiceThrowsException () {
        assertThrows(IllegalStateException.class, () -> {
        TaskManager t = new TaskManager();
        t.shutdown();
        t.shutdown();
        });
    }

    @Test
    public void testCachedExecutorServiceInstance() {

        TaskManager t = new TaskManager();
        assertNotNull(t, "Unexpected null TaskManager");

        ExecutorService item = t.getCachedExecutorService();
        try {
            assertNotNull(item);
        } finally {
            t.shutdown();
        }
    }

    @Test
    public void cachedWorkersRespectFactoryAndOwnership() throws Exception {
        CachedThreadExecutorService custom = new CachedThreadExecutorService(r -> new Thread(r, "factory-test"));
        CachedThreadExecutorService defaults = new CachedThreadExecutorService();
        try {
            assertEquals("factory-test", custom.submit(() -> Thread.currentThread().getName()).get(5, TimeUnit.SECONDS));
            assertEquals("ok", defaults.submit(() -> "ok").get(5, TimeUnit.SECONDS));
            assertEquals("ok", defaults.submit(new ProxiedCallable<>(custom, () -> "ok")).get(5, TimeUnit.SECONDS));
            assertThrows(IllegalStateException.class, custom::shutdown);
            assertThrows(IllegalStateException.class, defaults::shutdownNow);
        } finally {
            custom.shutdownShared();
            defaults.shutdownShared();
        }
        assertTrue(custom.awaitTermination(5, TimeUnit.SECONDS));
        assertTrue(defaults.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    public void localCancellationAndCompletion() throws Exception {
        TaskManager manager = new TaskManager();
        ScheduledExecutorService local = manager.getLocalScheduledExecutorService("test");
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        try {
            ScheduledFuture<Integer> pending = local.schedule(() -> 7, 1, TimeUnit.DAYS);
            assertThrows(TimeoutException.class, () -> pending.get(1, TimeUnit.NANOSECONDS));
            assertTrue(pending.cancel(false));
            assertThrows(CancellationException.class, () -> pending.get(5, TimeUnit.SECONDS));

            ScheduledFuture<?> running = local.schedule(() -> {
                started.countDown();
                try {
                    release.await();
                } catch (InterruptedException stopped) {
                    interrupted.countDown();
                }
            }, 0, TimeUnit.MILLISECONDS);
            assertTrue(started.await(5, TimeUnit.SECONDS));
            assertFalse(running.isDone());
            assertTrue(running.cancel(true));
            assertTrue(interrupted.await(5, TimeUnit.SECONDS));
            assertThrows(CancellationException.class, () -> running.get(5, TimeUnit.SECONDS));

            ScheduledFuture<Integer> done = local.schedule(() -> 42, 0, TimeUnit.MILLISECONDS);
            assertEquals(42, done.get(5, TimeUnit.SECONDS).intValue());
            assertEquals(42, done.get(0, TimeUnit.SECONDS).intValue());
            assertFalse(done.cancel(true));
        } finally {
            release.countDown();
            manager.shutdown();
        }
    }

    @Test
    public void failuresReachCallersAndReleaseMonitors() throws Exception {
        ScheduledThreadPoolExecutor monitor = new ScheduledThreadPoolExecutor(1);
        monitor.setRemoveOnCancelPolicy(true);
        SharedScheduledThreadPoolExecutor shared =
                new SharedScheduledThreadPoolExecutor(monitor, 1, Executors.defaultThreadFactory());
        ProxiedScheduledExecutorService local = new ProxiedScheduledExecutorService("test", shared);
        RuntimeException failure = new IllegalArgumentException("expected");
        Runnable bad = () -> { throw failure; };
        try {
            for (ScheduledExecutorService pool : new ScheduledExecutorService[] {shared, local}) {
                Future<?> result = pool.schedule(bad, 0, TimeUnit.MILLISECONDS);
                assertSame(failure, assertThrows(ExecutionException.class,
                        () -> result.get(5, TimeUnit.SECONDS)).getCause());
            }
            AtomicInteger count = new AtomicInteger();
            ScheduledFuture<?> periodic = shared.scheduleAtFixedRate(() -> {
                count.incrementAndGet();
                throw failure;
            }, 0, 1, TimeUnit.MILLISECONDS);
            assertSame(failure, assertThrows(ExecutionException.class,
                    () -> periodic.get(5, TimeUnit.SECONDS)).getCause());
            assertEquals(1, count.get());
            assertTrue(monitor.getQueue().isEmpty());
            assertThrows(IllegalStateException.class, shared::shutdown);
        } finally {
            local.shutdownNow();
            shared.shutdownNowShared();
            monitor.shutdownNow();
        }
    }

    @Test
    public void dispatchRejectionDoesNotStrandFuture() throws Exception {
        ExecutorService workers = Executors.newSingleThreadExecutor();
        workers.shutdown();
        try (ProxiedScheduledExecutorService local = new ProxiedScheduledExecutorService("test", workers)) {
            ScheduledFuture<Integer> task = local.schedule(() -> 5, 0, TimeUnit.SECONDS);
            assertTrue(assertThrows(ExecutionException.class,
                    () -> task.get(5, TimeUnit.SECONDS)).getCause() instanceof RejectedExecutionException);
            assertTrue(task.isDone());
        }
    }

    @Test
    public void restartAndShutdownReleaseTimers() throws Exception {
        for (int i = 0; i < 3; i++) {
            TaskManager manager = new TaskManager();
            ScheduledExecutorService first = manager.getLocalScheduledExecutorService("restart");
            ScheduledExecutorService shared = manager.getScheduledExecutorService();
            ScheduledExecutorService next;
            ScheduledFuture<?> pending;
            ScheduledFuture<?> delayed;
            try {
                assertSame(first, manager.getLocalScheduledExecutorService("restart"));
                first.shutdown();
                assertThrows(RejectedExecutionException.class, () -> first.submit(() -> 1));
                assertThrows(RejectedExecutionException.class,
                        () -> first.invokeAll(java.util.Collections.singletonList(() -> 1)));
                next = manager.getLocalScheduledExecutorService("restart");
                assertNotSame(first, next);
                assertEquals(1, next.schedule(() -> 1, 0, TimeUnit.SECONDS).get(5, TimeUnit.SECONDS).intValue());
                pending = next.schedule(() -> 1, 1, TimeUnit.DAYS);
                delayed = shared.schedule(() -> 1, 1, TimeUnit.DAYS);
                SelfCancellingTask task = new SelfCancellingTask() {
                    protected void execute() { fail("unexpected run"); }
                };
                task.cancel();
                ScheduledFuture<?> handle = shared.schedule(task, 1, TimeUnit.DAYS);
                task.setHandle(handle);
                assertTrue(handle.isCancelled());
            } finally {
                manager.shutdown();
            }
            for (ExecutorService pool : new ExecutorService[] {first, next, shared,
                    manager.getCachedExecutorService(), manager.getExecutorService()}) {
                assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
            }
            assertTrue(pending.isCancelled());
            assertTrue(delayed.isCancelled());
            assertThrows(IllegalStateException.class, () -> manager.getLocalScheduledExecutorService("after"));
        }
    }
}
