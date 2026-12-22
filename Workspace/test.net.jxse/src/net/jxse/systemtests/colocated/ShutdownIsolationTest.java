package net.jxse.systemtests.colocated;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxta.platform.JxtaApplication;
import net.jxta.platform.NetworkManager;
import net.jxta.platform.NetworkManager.ConfigMode;


@Disabled("Must fix")
public class ShutdownIsolationTest {

	@org.junit.jupiter.api.io.TempDir
    public java.io.File tempStorage;

    private NetworkManager aliceManager;
    private NetworkManager bobManager;
    private NetworkManager cliveManager;

    @BeforeEach
    public void initPeers() throws Exception {
        //aliceManager = new NetworkManager(ConfigMode.ADHOC, "alice", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("alice")).toFile().toURI());
        //bobManager = new NetworkManager(ConfigMode.ADHOC, "bob", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("bob")).toFile().toURI());
        //cliveManager = new NetworkManager(ConfigMode.ADHOC, "clive", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("clive")).toFile().toURI());
        
        aliceManager = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, "alice", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("alice")).toFile().toURI());
        bobManager = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, "bob", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("bob")).toFile().toURI());
        cliveManager = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, "clive", java.nio.file.Files.createDirectory(tempStorage.toPath().resolve("clive")).toFile().toURI());

        aliceManager.startNetwork();
        bobManager.startNetwork();
        cliveManager.startNetwork();
    }

    @AfterEach
    public void killPeers() throws Exception {
        if(aliceManager.isStarted()) {
        	aliceManager.stopNetwork();
        }

        if(bobManager.isStarted()) {
        	bobManager.stopNetwork();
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
