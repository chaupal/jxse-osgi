/*
 * Copyright (c) 2015 Nebarti, LLC. All rights reserved.
 *
 * based on work from DawningStreams, Inc. 2010
 *  
 */

package net.chaupal.practical.jxta.examples;

import net.jxse.OSGi.Services.JxseOSGiNetworkManagerService;
import net.jxse.configuration.JxsePeerConfiguration;
import net.jxse.configuration.JxsePeerConfiguration.ConnectionMode;
import net.jxta.id.IDFactory;
import net.jxta.peergroup.PeerGroupID;

import org.junit.jupiter.api.Test;
import org.osgi.util.tracker.ServiceTracker;

public class ConnectingWithOSGi {
    
    public static final String Name = "Example 160";
    
    @Test
    public void main() throws Exception {
        main(null);
    }

    public static void main(String[] args) throws Exception {
        org.osgi.framework.Bundle bundle = org.osgi.framework.FrameworkUtil.getBundle(ConnectingWithOSGi.class);
        if (bundle == null) throw new IllegalStateException("Start this example as an OSGi bundle");
        ServiceTracker<JxseOSGiNetworkManagerService, JxseOSGiNetworkManagerService> tracker =
                new ServiceTracker<>(bundle.getBundleContext(), JxseOSGiNetworkManagerService.class, null);
        tracker.open();
        try {
            JxseOSGiNetworkManagerService service = tracker.waitForService(5000);
            if (service == null) throw new IllegalStateException("Network manager service unavailable");
            JxsePeerConfiguration config = new JxsePeerConfiguration();
            config.setConnectionMode(ConnectionMode.ADHOC);
            config.setPeerID(IDFactory.newPeerID(PeerGroupID.worldPeerGroupID));
            config.setPeerInstanceName("Poupoudipou");
            service.setPeerConfiguration(config);
            net.jxta.core.platform.INetworkManager manager = service.getConfiguredNetworkManager();
            try {
                System.out.println("Started " + manager.startNetwork().getPeerID());
            } finally {
                manager.stopNetwork();
            }
        } finally {
            tracker.close();
        }
    }
}
