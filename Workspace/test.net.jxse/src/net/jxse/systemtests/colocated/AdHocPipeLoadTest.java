package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.platform.NetworkManager;


/**
 * Set of tests which send messages as quickly as possible on a single pipe, to ensure that
 * overall system stability is not compromised under load.
 */
@Disabled("slow test")
public class AdHocPipeLoadTest {

	public static final int NUM_MESSAGES = 1000;
	public static final int MESSAGE_SIZE = 1024 * 32;
	
	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;
	
	private NetworkManager aliceManager;
	private NetworkManager bobManager;
	
	@Test @Timeout(value = 60000, unit = java.util.concurrent.TimeUnit.MILLISECONDS)
	public void testTcp() throws Exception {
		aliceManager = PeerConfigurator.createTcpAdhocPeer("alice", 50000, tempStorage);
		bobManager = PeerConfigurator.createTcpAdhocPeer("bob", 50001, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	@Test @Timeout(value = 60000, unit = java.util.concurrent.TimeUnit.MILLISECONDS)
	public void testHttp() throws Exception {
		aliceManager = PeerConfigurator.createHttpAdhocPeer("alice", 50000, tempStorage);
		bobManager = PeerConfigurator.createHttpAdhocPeer("bob", 50001, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	@Test @Timeout(value = 60000, unit = java.util.concurrent.TimeUnit.MILLISECONDS)
	public void testHttp2() throws Exception {
		aliceManager = PeerConfigurator.createHttp2AdhocPeer("alice", 50000, tempStorage);
		bobManager = PeerConfigurator.createHttp2AdhocPeer("bob", 50001, tempStorage);
		startPeers();
		LoadTester.loadTestSinglePipe(aliceManager, bobManager, NUM_MESSAGES, MESSAGE_SIZE);
	}
	
	
	private void startPeers() throws Exception {
		aliceManager.startNetwork();
		bobManager.startNetwork();
		
		Thread.sleep(5000);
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
