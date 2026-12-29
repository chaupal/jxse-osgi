package net.jxta.test.util;

import java.io.File;
import net.jxta.core.platform.INetworkManager;
import net.jxta.impl.platform.JxtaApplication;
import net.jxta.peergroup.PeerGroup;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

/** A fresh, non-discovering peer with its own local identity for each test. */
public abstract class LocalPeerFixture {
    private INetworkManager manager;
    protected PeerGroup pg;

    @TempDir protected File home;

    @BeforeEach
    protected void startLocalPeer() throws Exception {
        manager = JxtaApplication.getNetworkManager(INetworkManager.ConfigMode.ADHOC,
                "local-test", home.toURI());
        manager.getConfigurator().setPrincipal("local-test");
        manager.getConfigurator().setPassword("password");
        manager.getConfigurator().setUseMulticast(false);
        manager.getConfigurator().setTcpInterfaceAddress("127.0.0.1");
        manager.getConfigurator().setTcpIncoming(false);
        pg = manager.startNetwork();
    }

    @AfterEach
    protected void stopLocalPeer() {
        if (manager != null) manager.stopNetwork();
    }
}
