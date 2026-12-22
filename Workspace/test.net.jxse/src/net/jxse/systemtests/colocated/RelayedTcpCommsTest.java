package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.platform.NetworkManager;


public class RelayedTcpCommsTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private NetworkManager aliceManager;
    private NetworkManager bobManager;
    private NetworkManager relayManager;
	
    @BeforeEach
    public void initPeers() throws Exception {
    	    
        String instanceName = "relay";
    	relayManager = PeerConfigurator.createTcpRdvRelayPeer(instanceName, 50000, tempStorage);
        relayManager.getConfigurator().setPrincipal(instanceName);
        relayManager.startNetwork();
        
        instanceName = "alice";
        aliceManager = PeerConfigurator.createTcpClientPeer(instanceName, relayManager, tempStorage);
        aliceManager.getConfigurator().setPrincipal(instanceName);
        aliceManager.startNetwork();
        
        instanceName = "bob";
        bobManager = PeerConfigurator.createTcpClientPeer(instanceName, relayManager, tempStorage);
        bobManager.getConfigurator().setPrincipal(instanceName);
        bobManager.startNetwork();
        
        assertTrue(aliceManager.waitForRendezvousConnection(30000), "Alice did not connect to rendezvous");
        assertTrue(bobManager.waitForRendezvousConnection(30000), "Bob did not connect to rendezvous");
    }

	@AfterEach
    public void killPeers() throws Exception {
        aliceManager.stopNetwork();
        bobManager.stopNetwork();
        relayManager.stopNetwork();
    }
	
	@Test @Timeout(value = 30000, unit = java.util.concurrent.TimeUnit.MILLISECONDS)
	public void testComms() throws Exception {
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
}
