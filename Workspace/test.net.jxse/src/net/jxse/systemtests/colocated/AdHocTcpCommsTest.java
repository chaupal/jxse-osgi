package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.platform.NetworkManager;


/**
 * Tests ad-hoc mode communication using the TCP transport. This test exists within
 * {@link AdHocCommsTest} however due to peer isolation issues it must currently
 * be run separately - placing it in it's own class ensures it is run in a forked
 * VM.
 */
public class AdHocTcpCommsTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;
	
	private NetworkManager aliceManager;
	private NetworkManager bobManager;
	
	@BeforeEach
	public void createPeers() throws Exception {
		String aliceInstanceName = "alice";
                String bobInstanceName = "bob";

                aliceManager = PeerConfigurator.createTcpAdhocPeer(aliceInstanceName, 58000, tempStorage);
                bobManager = PeerConfigurator.createTcpAdhocPeer(bobInstanceName, 58001, tempStorage);

                aliceManager.getConfigurator().setPrincipal(aliceInstanceName);
                bobManager.getConfigurator().setPrincipal(bobInstanceName);
		
		aliceManager.startNetwork();
		bobManager.startNetwork();
		
		// XXX: give the network managers time to stabilise
		Thread.sleep(5000L);
	}
	
	@Test
	public void testComms() throws Exception {
		SystemTestUtils.testPeerCommunication(aliceManager, bobManager);
	}
	
	@AfterEach
	public void killAlice() throws Exception {
		aliceManager.stopNetwork();
	}
	
	@AfterEach
	public void killBob() throws Exception {
		bobManager.stopNetwork();
	}
	
}
