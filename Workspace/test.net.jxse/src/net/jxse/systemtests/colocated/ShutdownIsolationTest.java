package net.jxse.systemtests.colocated;

import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxta.core.platform.INetworkManager;


public class ShutdownIsolationTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private INetworkManager aliceManager;
    private INetworkManager bobManager;
    private INetworkManager cliveManager;

    @BeforeEach
    public void initPeers() throws Exception {
        //aliceManager = new NetworkManager(ConfigMode.ADHOC, "alice", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("alice")).toFile().toURI());
        //bobManager = new NetworkManager(ConfigMode.ADHOC, "bob", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("bob")).toFile().toURI());
        //cliveManager = new NetworkManager(ConfigMode.ADHOC, "clive", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("clive")).toFile().toURI());
        
        aliceManager = PeerConfigurator.createTcpAdhocPeer("alice", 58310, tempStorage);
        bobManager = PeerConfigurator.createTcpAdhocPeer("bob", 58311, tempStorage);
        cliveManager = PeerConfigurator.createTcpAdhocPeer("clive", 58312, tempStorage);
        aliceManager.getConfigurator().setPrincipal("alice");
        bobManager.getConfigurator().setPrincipal("bob");
        cliveManager.getConfigurator().setPrincipal("clive");
        aliceManager.startNetwork();
        bobManager.startNetwork();
        cliveManager.startNetwork();
    }

    @AfterEach
    public void killPeers() throws Exception {
        try {
            if (aliceManager != null) aliceManager.stopNetwork();
        } finally {
            try {
                if (bobManager != null && bobManager.isStarted()) bobManager.stopNetwork();
            } finally {
                if (cliveManager != null) cliveManager.stopNetwork();
            }
        }
    }

    @Test
    public void testShutdownIsolation() throws Exception {
        bobManager.stopNetwork();

        assertTrue(aliceManager.isStarted());
        assertFalse(bobManager.isStarted());
        assertTrue(cliveManager.isStarted());

        SystemTestUtils.testPeerCommunication(aliceManager, cliveManager);
    }
}
