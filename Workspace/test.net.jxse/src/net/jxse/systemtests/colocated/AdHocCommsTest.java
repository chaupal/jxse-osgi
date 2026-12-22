package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.platform.NetworkManager;


/** Run each transport in a separate JVM with tests.py. */
public class AdHocCommsTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;
	
	private NetworkManager aliceManager;
	private NetworkManager bobManager;
	
	@Test @Timeout(120)
	public void testTcpComms() throws Exception {
            String aliceInstanceName = "alice";
            String bobInstanceName = "bob";
            
            aliceManager = PeerConfigurator.createTcpAdhocPeer(aliceInstanceName, 58000, tempStorage);
            bobManager = PeerConfigurator.createTcpAdhocPeer(bobInstanceName, 58001, tempStorage);
            
                
            startPeers();
            SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
	
	@Test @Timeout(120)
	public void testHttpComms() throws Exception {
		aliceManager = PeerConfigurator.createHttpAdhocPeer("alice", 58000, tempStorage);
		bobManager = PeerConfigurator.createHttpAdhocPeer("bob", 58001, tempStorage);
		startPeers();
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
	
	@Test @Timeout(120)
	public void testHttp2Comms() throws Exception {
		aliceManager = PeerConfigurator.createHttp2AdhocPeer("alice", 58000, tempStorage);
		bobManager = PeerConfigurator.createHttp2AdhocPeer("bob", 58001, tempStorage);
		startPeers();
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}

	private void startPeers() throws Exception {
		aliceManager.getConfigurator().setPrincipal("alice");
		bobManager.getConfigurator().setPrincipal("bob");
		aliceManager.startNetwork();
		bobManager.startNetwork();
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
