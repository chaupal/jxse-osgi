package net.jxta.tutorial.local;

import java.io.IOException;
import java.net.URI;
import net.jxta.core.platform.INetworkConfigurator;
import net.jxta.core.platform.INetworkManager;
import net.jxta.core.platform.INetworkManager.ConfigMode;
import net.jxta.exception.ConfiguratorException;
import net.jxta.exception.PeerGroupException;
import net.jxta.peergroup.PeerGroup;

/** Optional two-process loopback profile. Direct main launches keep their original settings. */
public final class LocalNetwork {
    private LocalNetwork() {}

    public static PeerGroup start(INetworkManager manager)
            throws IOException, PeerGroupException, ConfiguratorException {
        String role = System.getProperty("tutorial.role");
        if (role == null) {
            return manager.startNetwork();
        }
        boolean server = "server".equals(role);
        ConfigMode mode = server ? ConfigMode.RENDEZVOUS : ConfigMode.EDGE;
        if (manager.getMode() != mode) {
            manager.setMode(mode);
        }
        int port = Integer.getInteger("tutorial.port", 47100);
        INetworkConfigurator config = manager.getConfigurator();
        config.setTcpEnabled(true);
        config.setTcpIncoming(true);
        config.setTcpOutgoing(true);
        config.setTcpInterfaceAddress("127.0.0.1");
        int local = server ? port : port + 1;
        // Netty otherwise falls back to another port, invalidating the client's seed.
        config.setTcpPort(local);
        config.setTcpStartPort(local);
        config.setTcpEndPort(local);
        config.setHttpEnabled(false);
        config.setHttp2Enabled(false);
        config.setUseMulticast(false);
        config.clearRelaySeeds();
        config.clearRelaySeedingURIs();
        config.clearRendezvousSeeds();
        config.clearRendezvousSeedingURIs();
        config.setUseOnlyRelaySeeds(true);
        config.setUseOnlyRendezvousSeeds(true);
        URI seed = URI.create("tcp://127.0.0.1:" + port);
        if (!server) {
            config.addSeedRendezvous(seed);
        }
        PeerGroup group = manager.startNetwork();
        if (!server && !manager.waitForRendezvousConnection(30000)) {
            manager.stopNetwork();
            throw new IOException("No rendezvous at " + seed + ". Start the matching server first.");
        }
        System.out.println("JXTA " + role + " online " + group.getPeerID() + " via " + seed);
        return group;
    }
}
