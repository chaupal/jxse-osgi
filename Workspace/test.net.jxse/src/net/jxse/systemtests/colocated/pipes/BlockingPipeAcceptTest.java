package net.jxse.systemtests.colocated.pipes;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import net.jxse.systemtests.colocated.SystemTestUtils;
import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.impl.pipe.JxtaBiDiPipe;
import net.jxta.impl.pipe.JxtaServerPipe;
import net.jxta.core.platform.INetworkManager;

public class BlockingPipeAcceptTest {

    @org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private INetworkManager aliceManager;
    private INetworkManager bobManager;
    private INetworkManager relayManager;

    @BeforeEach
    public void initPeers() throws Exception {
        String aliceInstanceName = "alice";
        String bobInstanceName = "bob";
        String relayInstanceName = "relay";
            
    	relayManager = PeerConfigurator.createTcpRdvRelayPeer(relayInstanceName, 50000, tempStorage);
        aliceManager = PeerConfigurator.createTcpClientPeer(aliceInstanceName, relayManager, tempStorage);
        bobManager = PeerConfigurator.createTcpClientPeer(bobInstanceName, relayManager, tempStorage);
        
        aliceManager.getConfigurator().setPrincipal(aliceInstanceName);
        bobManager.getConfigurator().setPrincipal(bobInstanceName);
        relayManager.getConfigurator().setPrincipal(relayInstanceName);

        relayManager.startNetwork();
        aliceManager.startNetwork();
        bobManager.startNetwork();
        
        // XXX: frustratingly, this test does not pass reliably unless time is given to 
        // the peers to connect to the Rdv/Relay peer and settle down. Otherwise, the 
        // pipe accept request is never received by alice unless bob explicitly retries.
        assertTrue(aliceManager.waitForRendezvousConnection(30000), "Alice did not connect to rendezvous");
        assertTrue(bobManager.waitForRendezvousConnection(30000), "Bob did not connect to rendezvous");
    }

    @AfterEach
    public void killPeers() throws Exception {
        aliceManager.stopNetwork();
        bobManager.stopNetwork();
        relayManager.stopNetwork();
    }

    @Test @Timeout(value = 60000, unit = java.util.concurrent.TimeUnit.MILLISECONDS)
    public void testBlockingAccept() throws Exception {
        CountDownLatch aliceReceivedRequest = new CountDownLatch(1);
        CountDownLatch bobReceivedResponse = new CountDownLatch(1);

        try (JxtaServerPipe aliceServerPipe = SystemTestUtils.createServerPipe(aliceManager)) {
            aliceServerPipe.setPipeTimeout(0);
            FutureTask<JxtaBiDiPipe> accepted = new FutureTask<>(aliceServerPipe::accept);
            new Thread(accepted, "Alice pipe accept").start();

            try (JxtaBiDiPipe bobClientPipe = new JxtaBiDiPipe(bobManager.getNetPeerGroup(),
                    aliceServerPipe.getPipeAdv(), 2000, event -> bobReceivedResponse.countDown());
                 JxtaBiDiPipe alicePipeEnd = accepted.get(15, TimeUnit.SECONDS)) {
                alicePipeEnd.setMessageListener(event -> aliceReceivedRequest.countDown());

                bobClientPipe.sendMessage(SystemTestUtils.createMessage("hello alice"));
                assertTrue(aliceReceivedRequest.await(15, TimeUnit.SECONDS),
                        "Timeout while waiting for bob -> alice message");

                alicePipeEnd.sendMessage(SystemTestUtils.createMessage("hello bob"));
                assertTrue(bobReceivedResponse.await(15, TimeUnit.SECONDS),
                        "Timeout while waiting for alice -> bob message");
            } finally {
                accepted.cancel(true);
            }
        }
    }
}
