package net.jxta.impl.pipe;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.jxta.document.AdvertisementFactory;
import net.jxta.endpoint.Message;
import net.jxta.id.IDFactory;
import net.jxta.peergroup.PeerGroupID;
import net.jxta.pipe.InputPipe;
import net.jxta.pipe.PipeService;
import net.jxta.protocol.PipeAdvertisement;
import org.junit.jupiter.api.Test;

class InputPipeWaitTest {
    private InputPipeImpl open() throws Exception {
        PipeAdvertisement adv = (PipeAdvertisement) AdvertisementFactory.newAdvertisement(
                PipeAdvertisement.getAdvertisementType());
        adv.setPipeID(IDFactory.newPipeID(PeerGroupID.defaultNetPeerGroupID));
        adv.setType(PipeService.UnicastType);
        return new InputPipeImpl(new PipeRegistrar() {
            public boolean register(InputPipe pipe) { return true; }
            public boolean forget(InputPipe pipe) { return true; }
        }, adv, null);
    }

    private FutureTask<Message> waiting(InputPipe pipe) {
        FutureTask<Message> task = new FutureTask<>(pipe::waitForMessage);
        Thread worker = new Thread(task, "input pipe test");
        worker.setDaemon(true);
        worker.start();
        assertThrows(TimeoutException.class, () -> task.get(100, TimeUnit.MILLISECONDS));
        return task;
    }

    @Test void blocksUntilDelivery() throws Exception {
        try (InputPipeImpl pipe = open()) {
            FutureTask<Message> task = waiting(pipe);
            Message message = new Message();
            pipe.processIncomingMessage(message, null, null);
            assertSame(message, task.get(3, TimeUnit.SECONDS));
        }
    }

    @Test void closeReleasesReaders() throws Exception {
        InputPipeImpl pipe = open();
        FutureTask<Message> first = waiting(pipe);
        FutureTask<Message> second = waiting(pipe);
        pipe.close();
        assertNull(first.get(3, TimeUnit.SECONDS));
        assertNull(second.get(3, TimeUnit.SECONDS));
        assertNull(pipe.waitForMessage());
    }

    @Test void pollUsesMilliseconds() throws Exception {
        try (InputPipeImpl pipe = open()) {
            FutureTask<Message> task = new FutureTask<>(() -> pipe.poll(100));
            Thread worker = new Thread(task, "input pipe timeout test");
            worker.setDaemon(true);
            worker.start();
            assertNull(task.get(3, TimeUnit.SECONDS));
        }
    }
}
