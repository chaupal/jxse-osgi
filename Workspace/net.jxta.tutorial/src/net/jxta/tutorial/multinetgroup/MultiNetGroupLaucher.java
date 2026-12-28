/*
 * MultiNetGroupLaucher.java
 *
 * Created on July 17, 2007, 9:30 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */
package net.jxta.tutorial.multinetgroup;

import java.io.File;
import java.net.URI;

import net.jxta.document.MimeMediaType;
import net.jxta.document.XMLDocument;
import net.jxta.exception.ConfiguratorException;
import net.jxta.exception.PeerGroupException;
import net.jxta.peer.PeerID;
import net.jxta.core.peergroup.IModuleDefinitions;
import net.jxta.peergroup.PeerGroup;
import net.jxta.peergroup.PeerGroupID;
import net.jxta.core.platform.INetworkConfigurator;
import net.jxta.protocol.ModuleImplAdvertisement;
import net.jxta.tutorial.id.IDTutorial;
import net.jxta.impl.endpoint.mcast.McastTransport;
import net.jxta.impl.peergroup.StdPeerGroupParamAdv;
import net.jxta.impl.platform.NetworkConfigurator;
import net.jxta.impl.platform.WorldPeerGroupFactory;

/**
 * This sample shows how to construct multiple infrastructure (Network) Peer
 * Groups.
 */
public class MultiNetGroupLaucher {

    /**
     * The name of our peer.
     */
    private final static String PEER_NAME = "Peer";

    /**
     * Configure and start the World Peer Group.
     *
     * @param storeHome The location JXTA will use to store all persistent data.
     * @param peername  The name of the peer.
     * @throws PeerGroupException Thrown for errors creating the world peer group.
     * @return the world peergroup
     * @throws ConfiguratorException 
     */
    public static PeerGroup startJXTA(URI storeHome, String peername) throws PeerGroupException, ConfiguratorException {
        INetworkConfigurator worldGroupConfig = NetworkConfigurator.newAdHocConfiguration(storeHome);

        PeerID peerid = IDTutorial.createPeerID(PeerGroupID.worldPeerGroupID, peername);
        worldGroupConfig.setName(peername);
        worldGroupConfig.setPeerID(peerid);
        // Disable multicast because we will be using a separate multicast in each group.
        worldGroupConfig.setUseMulticast(false);

        // Instantiate the world peer group
        WorldPeerGroupFactory wpgf = new WorldPeerGroupFactory(worldGroupConfig.getPlatformConfig(), storeHome);

        PeerGroup wpg = wpgf.getWorldPeerGroup();

        System.out.println("JXTA World Peer Group : " + wpg + " started!");

        return wpg;
    }

    /**
     * Configure and start a separate top-level JXTA domain.
     *
     * @param wpg        The JXTA context into which the domain will run.
     * @param domainName The name of the domain.
     * @throws PeerGroupException Thrown for errors creating the domain.
     * @return the net peergroup
     */
    public static PeerGroup startDomain(PeerGroup wpg, String domainName) throws PeerGroupException {
        assert wpg.getPeerGroupID().equals(PeerGroupID.worldPeerGroupID);

        ModuleImplAdvertisement npgImplAdv;
        try {
            npgImplAdv = wpg.getAllPurposePeerGroupImplAdvertisement();
            npgImplAdv.setModuleSpecID(IModuleDefinitions.allPurposePeerGroupSpecID);

            StdPeerGroupParamAdv params = new StdPeerGroupParamAdv(npgImplAdv.getParam());

            params.addProto(McastTransport.MCAST_TRANSPORT_CLASSID, McastTransport.MCAST_TRANSPORT_SPECID);

            npgImplAdv.setParam((XMLDocument) params.getDocument(MimeMediaType.XMLUTF8));
        } catch (Exception failed) {
            throw new PeerGroupException("Could not construct domain ModuleImplAdvertisement", failed);
        }

        // Configure the domain

        INetworkConfigurator domainConfig = NetworkConfigurator.newAdHocConfiguration(wpg.getStoreHome());

        PeerGroupID domainID = IDTutorial.createPeerGroupID(domainName);
        domainConfig.setInfrastructureID(domainID);
        domainConfig.setName(wpg.getPeerName());
        domainConfig.setPeerID(wpg.getPeerID());
        domainConfig.setUseMulticast(true);
        int domainMulticastPort = 1025 + Math.floorMod(domainName.hashCode(), 60000);
        domainConfig.setMulticastPort(domainMulticastPort);

        try {
            net.jxta.impl.peergroup.GenericPeerGroup.setGroupConfigAdvertisement(
                    domainID, domainConfig.getPlatformConfig());
            PeerGroup domain = (PeerGroup) wpg.loadModule(domainID, npgImplAdv);
            domain.publishGroup(domainName, "Tutorial domain " + domainName);
            System.out.println("Peer Group : " + domain + " started!");
            return domain;
        } catch (Exception failure) {
            throw new PeerGroupException("Cannot create " + domainName, failure);
        }
    }

    public static void main(String args[]) throws Throwable {
        final URI storeHome = new File(".jxta/").toURI();

        PeerGroup wpg = startJXTA(storeHome, PEER_NAME);

        try {
            PeerGroup cluster1 = startDomain(wpg, "cluster1");
            try {
                PeerGroup cluster2 = startDomain(wpg, "cluster2");
                try {
                    if (cluster1.getPeerGroupID().equals(cluster2.getPeerGroupID())) {
                        throw new IllegalStateException("Domains must have distinct IDs");
                    }
                } finally {
                    cluster2.stopApp();
                }
            } finally {
                cluster1.stopApp();
            }
        } finally {
            wpg.stopApp();
        }
        System.out.println("Both domains stopped");
    }
}
