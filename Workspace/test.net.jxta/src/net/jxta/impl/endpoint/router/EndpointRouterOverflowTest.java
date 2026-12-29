package net.jxta.impl.endpoint.router;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.Message;
import net.jxta.endpoint.Messenger;
import net.jxta.endpoint.OutgoingMessageEvent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EndpointRouterOverflowTest {
    private static Messenger busy(AtomicInteger attempts, int rejectCount) {
        return (Messenger) Proxy.newProxyInstance(Messenger.class.getClassLoader(),
                new Class<?>[] {Messenger.class}, (proxy, method, args) -> {
                    if ("getDestinationAddress".equals(method.getName())) {
                        return new EndpointAddress("tcp", "127.0.0.1:9701", null, null);
                    }
                    if ("sendMessageN".equals(method.getName())) {
                        Message message = (Message) args[0];
                        assertNull(message.getMessageProperty(Messenger.class));
                        if (attempts.incrementAndGet() > rejectCount) {
                            return true;
                        }
                        message.setMessageProperty(Messenger.class, OutgoingMessageEvent.OVERFLOW);
                        return false;
                    }
                    throw new AssertionError(method);
                });
    }

    @Test
    public void busyTcpMessengerRetriesUnacceptedMessage() throws IOException {
        AtomicInteger attempts = new AtomicInteger();
        assertTrue(EndpointRouter.sendWithRetry(busy(attempts, 1), new Message()));
        assertEquals(2, attempts.get());
    }

    @Test
    public void persistentOverflowFailsInsteadOfReportingDelivery() {
        AtomicInteger attempts = new AtomicInteger();
        assertThrows(IOException.class, () -> EndpointRouter.sendWithRetry(busy(attempts, 100), new Message()));
        assertEquals(20, attempts.get());
    }

    @Test
    public void interruptionStopsRetry() {
        AtomicInteger attempts = new AtomicInteger();
        Messenger messenger = busy(attempts, 100);
        Thread.currentThread().interrupt();
        try {
            assertThrows(IOException.class, () -> EndpointRouter.sendWithRetry(messenger, new Message()));
            assertTrue(Thread.currentThread().isInterrupted());
            assertEquals(1, attempts.get());
        } finally {
            Thread.interrupted();
        }
    }
}
