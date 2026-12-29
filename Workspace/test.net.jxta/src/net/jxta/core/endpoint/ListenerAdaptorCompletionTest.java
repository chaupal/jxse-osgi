package net.jxta.core.endpoint;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.jxta.endpoint.Message;
import net.jxta.endpoint.Messenger;
import net.jxta.endpoint.OutgoingMessageEvent;
import net.jxta.endpoint.OutgoingMessageEventListener;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ListenerAdaptorCompletionTest {
    @Test
    void queuedNotificationsCompleteEachRegistrationOnce() throws Exception {
        BlockingQueue<Runnable> jobs = new LinkedBlockingQueue<>();
        ListenerAdaptor adaptor = new ListenerAdaptor(Thread.currentThread().getThreadGroup(), jobs::add);
        AtomicInteger calls = new AtomicInteger();
        OutgoingMessageEventListener listener = new OutgoingMessageEventListener() {
            public void messageSendSucceeded(OutgoingMessageEvent event) { calls.incrementAndGet(); }
            public void messageSendFailed(OutgoingMessageEvent event) { fail("Unexpected send failure"); }
        };
        try {
            Message message = new Message();
            assertTrue(adaptor.watchMessage(listener, message));
            Runnable first = jobs.poll(5, TimeUnit.SECONDS);
            assertNotNull(first);
            // Hold the initial state check until the completion is queued as well.
            message.setMessageProperty(Messenger.class, OutgoingMessageEvent.SUCCESS);
            Runnable stale = jobs.poll(5, TimeUnit.SECONDS);
            assertNotNull(stale);
            first.run();
            assertEquals(1, calls.get());
            assertTrue(adaptor.watchMessage(listener, message));
            Runnable next = jobs.poll(5, TimeUnit.SECONDS);
            assertNotNull(next);
            stale.run();
            assertEquals(1, calls.get());
            next.run();
            assertEquals(2, calls.get());
        } finally {
            adaptor.shutdown();
        }
    }
}
