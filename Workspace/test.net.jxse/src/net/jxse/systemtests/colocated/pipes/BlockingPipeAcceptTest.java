package net.jxse.systemtests.colocated.pipes;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import net.jxse.systemtests.colocated.SystemTestUtils;
import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.pipe.PipeMsgEvent;
import net.jxta.pipe.PipeMsgListener;
import net.jxta.platform.NetworkManager;
import net.jxta.util.JxtaBiDiPipe;
import net.jxta.util.JxtaServerPipe;


public class BlockingPipeAcceptTest {

    @org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private NetworkManager aliceManager;
    private NetworkManager bobManager;
    private NetworkManager relayManager;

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
    	
    	// these latches are used to control the concurrency that is necessary to test the blocking
    	// API, and waiting for asynchronous delivery of messages.
    	final CountDownLatch connectionAcceptLatch = new CountDownLatch(1);
    	final CountDownLatch aliceReceivedRequest = new CountDownLatch(1);
    	final CountDownLatch bobReceivedResponse = new CountDownLatch(1);
    	AtomicReference<JxtaBiDiPipe> acceptedPipe = new AtomicReference<JxtaBiDiPipe>(null);
    	
    	// create the server pipe, and have alice wait for an incoming connection (in another thread)
    	JxtaServerPipe aliceServerPipe = SystemTestUtils.createServerPipe(aliceManager);
    	aliceServerPipe.setPipeTimeout(0);
    	aliceWait(aliceServerPipe, connectionAcceptLatch, acceptedPipe);
    	
    	// have bob attempt to connect to alice's server pipe
    	JxtaBiDiPipe bobClientPipe = new JxtaBiDiPipe(bobManager.getNetPeerGroup(), aliceServerPipe.getPipeAdv(), 2000, new PipeMsgListener() {
			public void pipeMsgEvent(PipeMsgEvent event) {
				bobReceivedResponse.countDown();
			}
		});
    	
    	assertTrue(connectionAcceptLatch.await(15, TimeUnit.SECONDS), "Timeout while waiting for pipe accept");
    	
    	// configure alice's end of the newly created BidiPipe
    	final JxtaBiDiPipe alicePipeEnd = acceptedPipe.get();
    	alicePipeEnd.setMessageListener(new PipeMsgListener() {
			public void pipeMsgEvent(PipeMsgEvent event) {
				aliceReceivedRequest.countDown();
			}
		});
    	
    	// send the messages in each direction to test the pipe is functioning
    	bobClientPipe.sendMessage(SystemTestUtils.createMessage("hello alice"));
    	assertTrue(aliceReceivedRequest.await(15, TimeUnit.SECONDS), "Timeout while waiting for bob -> alice message");
    	
    	alicePipeEnd.sendMessage(SystemTestUtils.createMessage("hello bob"));
    	assertTrue(bobReceivedResponse.await(15, TimeUnit.SECONDS), "Timeout while waiting for alice -> bob message");
    }

	private void aliceWait(final JxtaServerPipe serverPipe, final CountDownLatch connectionAcceptLatch, final AtomicReference<JxtaBiDiPipe> accepted) {
		new Thread(new Runnable() {

			public void run() {
				try {
					accepted.set(serverPipe.accept());
					connectionAcceptLatch.countDown();
				} catch (IOException e) {
					System.err.println("Failed to accept");
					e.printStackTrace();
				}
			}
		}).start();
	}
}
