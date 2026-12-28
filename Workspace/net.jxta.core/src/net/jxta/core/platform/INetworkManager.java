package net.jxta.core.platform;

import java.io.IOException;
import java.net.URI;

import net.jxta.exception.ConfiguratorException;
import net.jxta.exception.PeerGroupException;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;
import net.jxta.peergroup.PeerGroupID;
import net.jxta.rendezvous.RendezvousEvent;

public interface INetworkManager {

	/**
	 * Define node standard node operating modes
	 */
	enum ConfigMode {
	
	    /**
	     * A AD-HOC node
	     */
	    ADHOC,
	    /**
	     * A Edge node
	     */
	    EDGE,
	    /**
	     * A Rendezvous node
	     */
	    RENDEZVOUS,
	    /**
	     * A Relay node
	     */
	    RELAY,
	    /**
	     * Rendezvous and a Relay
	     */
	    RENDEZVOUS_RELAY,
	    /**
	     * JXME Proxy node
	     *
	     * @since 2.6 Will be removed in a future release
	     */
	    @Deprecated
	    PROXY,
	    /**
	     * A Rendezvous, Relay, and JXME Proxy node
	     */
	    SUPER
	}

	public String DEFAULT_INSTANCE_HOME = ".jxta/";


	INetworkConfigurator getConfigurator() throws IOException;

	/**
	 * Getter for property 'infrastructureID'.
	 *
	 * @return Value for property 'infrastructureID'.
	 */
	PeerGroupID getInfrastructureID();

	/**
	 * Setter for property 'infrastructureID'.
	 *
	 * @param infrastructureID Value to set for property 'infrastructureID'.
	 */
	void setInfrastructureID(PeerGroupID infrastructureID);

	/**
	 * Getter for property 'instanceName'.
	 *
	 * @return Value for property 'instanceName'.
	 */
	String getInstanceName();

	/**
	 * Getter for property 'instanceHome'.
	 *
	 * @return Value for property 'instanceHome'.
	 */
	URI getInstanceHome();

	/**
	 * Getter for property node operating 'mode'.
	 *
	 * @return Value for property 'mode'.
	 */
	ConfigMode getMode();

	/**
	 * Setter for property 'mode'.
	 *
	 * @param mode Value to set for property 'mode'.
	 * @throws IOException if an io error occurs
	 */
	void setMode(ConfigMode mode) throws IOException;

	/**
	 * Getter for property 'peerID'.
	 *
	 * @return Value for property 'peerID'.
	 */
	PeerID getPeerID();

	/**
	 * Setter for property 'peerID'.
	 *
	 * @param peerID Value to set for property 'peerID'.
	 */
	void setPeerID(PeerID peerID);

	/**
	 * Getter for property 'configPersistent'.
	 *
	 * @return Value for property 'configPersistent'.
	 */
	boolean isConfigPersistent();

	/**
	 * Setter for property 'configPersistent'. If enabled, the PlatformConfig is persisted
	 * when {@code startNetwork()} is called.
	 *
	 * @param persisted Value to set for property 'configPersistent'.
	 */
	void setConfigPersistent(boolean persisted);

	/**
	 * Creates and starts the JXTA infrastructure peer group (aka NetPeerGroup) based on the specified mode
	 * template. This class also registers a listener for rendezvous events.
	 *
	 * @return The Net Peer Group
	 * @throws net.jxta.exception.PeerGroupException
	 *                             if the group fails to initialize
	 * @throws java.io.IOException if an io error occurs
	 * @throws net.jxta.exception.ConfiguratorException if platform is not configured properly
	 */
	PeerGroup startNetwork() throws PeerGroupException, IOException, ConfiguratorException;

	/**
	 * Stops NetPeerGroup
	 */
	void stopNetwork();

	/**
	 * Gets the netPeerGroup object
	 *
	 * @return The netPeerGroup value
	 */
	PeerGroup getNetPeerGroup();

	/**
	 * Blocks only, if not connected to a rendezvous, or until a connection to rendezvous node occurs.
	 *
	 * @param timeout timeout in milliseconds, a zero timeout of waits forever
	 * @return true if connected to a rendezvous, false otherwise
	 */
	boolean waitForRendezvousConnection(long timeout);

	/**
	 * rendezvousEvent the rendezvous event
	 *
	 * @param event rendezvousEvent
	 */
	void rendezvousEvent(RendezvousEvent event);

	/**
	 * Registers a Runtime shutdown hook to cleanly shutdown the JXTA platform
	 */
	void registerShutdownHook();

	/**
	 * Unregisters a Runtime shutdown hook to cleanly shutdown the JXTA platform
	 */
	void unregisterShutdownHook();

	/**
	 * Returns true if started
	 *
	 * @return true if started
	 */
	boolean isStarted();
}