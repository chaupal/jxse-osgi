package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.core.platform.INetworkManager;


/** Run each transport in a separate JVM with tests.py. */
public class RelayedCommsTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;
	
	private INetworkManager relayManager;
	private INetworkManager aliceManager;
	private INetworkManager bobManager;
	
	@Test @Timeout(120)
	public void testTcpComms() throws Exception {
		relayManager = PeerConfigurator.createTcpRdvRelayPeer("relay", 58000, tempStorage);
		aliceManager = PeerConfigurator.createTcpClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createTcpClientPeer("bob", relayManager, tempStorage);
		
		startPeers();
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
	
	@Test @Timeout(120)
	public void testHttpComms() throws Exception {
		relayManager = PeerConfigurator.createHttpRdvRelayPeer("relay", 58000, tempStorage);
		aliceManager = PeerConfigurator.createHttpClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createHttpClientPeer("bob", relayManager, tempStorage);
		
		startPeers();
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
	
	@Test @Timeout(120)
	public void testHttp2Comms() throws Exception {
		relayManager = PeerConfigurator.createHttp2RdvRelayPeer("relay", 58000, tempStorage);
		aliceManager = PeerConfigurator.createHttp2ClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createHttp2ClientPeer("bob", relayManager, tempStorage);
		
		startPeers();
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}

	private void startPeers() throws Exception {
		relayManager.getConfigurator().setPrincipal("relay");
		relayManager.startNetwork();
		aliceManager.getConfigurator().setPrincipal("alice");
		bobManager.getConfigurator().setPrincipal("bob");
		aliceManager.startNetwork();
		bobManager.startNetwork();
		assertTrue(aliceManager.waitForRendezvousConnection(30000), "Alice did not connect to rendezvous");
		assertTrue(bobManager.waitForRendezvousConnection(30000), "Bob did not connect to rendezvous");
	}

	@AfterEach
	public void stopPeers() {
		// Keep the relay available while both clients release their connections.
		try {
			if (aliceManager != null) aliceManager.stopNetwork();
		} finally {
			try {
				if (bobManager != null) bobManager.stopNetwork();
			} finally {
				if (relayManager != null) relayManager.stopNetwork();
			}
		}
	}
}
