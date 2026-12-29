package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.core.platform.INetworkManager;


public class RelayedTcpCommsTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private INetworkManager aliceManager;
    private INetworkManager bobManager;
    private INetworkManager relayManager;
	
    @BeforeEach
    public void initPeers() throws Exception {
    	    
        String instanceName = "relay";
    	relayManager = PeerConfigurator.createTcpRdvRelayPeer(instanceName, 46322, tempStorage);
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
