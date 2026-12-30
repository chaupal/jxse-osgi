package net.jxse.systemtests.colocated;

import com.google.gson.JsonObject;
import java.io.File;
import net.jxse.json.JsonMessage;
import net.jxse.systemtests.colocated.configs.PeerConfigurator;
import net.jxta.core.platform.INetworkManager;
import net.jxta.endpoint.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class JsonCommsTest {
    @Test @Timeout(120)
    void peerDescriptionOverTcp(@TempDir File store) throws Exception {
        INetworkManager alice = PeerConfigurator.createTcpAdhocPeer("alice", 58000, store);
        INetworkManager bob = PeerConfigurator.createTcpAdhocPeer("bob", 58001, store);
        try {
            alice.getConfigurator().setPrincipal("alice");
            bob.getConfigurator().setPrincipal("bob");
            alice.startNetwork();
            bob.startNetwork();
            JsonObject description = new JsonObject();
            description.addProperty("version", 1);
            description.addProperty("peerId", bob.getNetPeerGroup().getPeerID().toString());
            description.addProperty("name", "Bob in Zürich");
            Message message = new Message();
            message.addMessageElement("app", JsonMessage.encode("peer", description));
            Message received = SystemTestUtils.exchangeRequest(alice, bob, message);
            assertEquals(description, JsonMessage.decode(received.getMessageElement("app", "peer"), 4096));
        } finally {
            try {
                bob.stopNetwork();
            } finally {
                alice.stopNetwork();
            }
        }
    }
}
