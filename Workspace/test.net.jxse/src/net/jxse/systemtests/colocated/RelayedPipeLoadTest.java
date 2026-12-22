package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.platform.NetworkManager;


/**
 * Set of tests which send messages as quickly as possible on a single pipe, to ensure that
 * overall system stability is not compromised under load.
 * 
 * Similarly to {@link RelayedCommsTest}, these tests cannot be run together
 * due to relay isolation issues which should be investigated further.
 */
@Disabled("broken due to peer isolation issues")
public class RelayedPipeLoadTest {

	public static final int NUM_MESSAGES = 10000;
	public static final int MESSAGE_SIZE = 1024 * 32;
	
	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;
	
	private NetworkManager relayManager;
	private NetworkManager aliceManager;
	private NetworkManager bobManager;
	
	@Test
	public void testTcp() throws Exception {
		relayManager = PeerConfigurator.createTcpRdvRelayPeer("relay", 50000, tempStorage);
		aliceManager = PeerConfigurator.createTcpClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createTcpClientPeer("bob", relayManager, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	@Test
	public void testHttp() throws Exception {
		relayManager = PeerConfigurator.createHttpRdvRelayPeer("relay", 50000, tempStorage);
		aliceManager = PeerConfigurator.createHttpClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createHttpClientPeer("bob", relayManager, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	@Test
	public void testHttp2() throws Exception {
		relayManager = PeerConfigurator.createHttp2RdvRelayPeer("relay", 50000, tempStorage);
		aliceManager = PeerConfigurator.createHttp2ClientPeer("alice", relayManager, tempStorage);
		bobManager = PeerConfigurator.createHttp2ClientPeer("bob", relayManager, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	
	private void startPeers() throws Exception {
		relayManager.startNetwork();
		aliceManager.startNetwork();
		bobManager.startNetwork();
		
		Thread.sleep(5000);
	}

	@AfterEach
	public void killRelay() {
		if(relayManager != null) {
			relayManager.stopNetwork();
			relayManager = null;
		}
	}

	@AfterEach
	public void killAlice() {
		if(aliceManager != null) {
			aliceManager.stopNetwork();
			aliceManager = null;
		}
	}
	
	@AfterEach
	public void killBob() {
		if(bobManager != null) {
			bobManager.stopNetwork();
			bobManager = null;
		}
	}
	
}
