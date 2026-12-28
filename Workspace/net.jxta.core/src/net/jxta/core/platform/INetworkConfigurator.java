package net.jxta.core.platform;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.security.PrivateKey;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Set;

import net.jxta.document.XMLElement;
import net.jxta.exception.ConfiguratorException;
import net.jxta.id.ID;
import net.jxta.peer.PeerID;
import net.jxta.protocol.ConfigParams;

public interface INetworkConfigurator {

	/**
	 * Relay off Mode
	 */
	int RELAY_OFF = 1 << 2;
	/**
	 * Relay client Mode
	 */
	int RELAY_CLIENT = 1 << 3;
	/**
	 * Relay Server Mode
	 */
	int RELAY_SERVER = 1 << 4;
	/**
	 * Proxy Server Mode
	 */
	int PROXY_SERVER = 1 << 5;
	/**
	 * TCP transport client Mode
	 */
	int TCP_CLIENT = 1 << 6;
	/**
	 * TCP transport Server Mode
	 */
	int TCP_SERVER = 1 << 7;
	/**
	 * HTTP transport client Mode
	 */
	int HTTP_CLIENT = 1 << 8;
	/**
	 * HTTP transport server Mode
	 */
	int HTTP_SERVER = 1 << 9;
	/**
	 * IP multicast transport Mode
	 */
	int IP_MULTICAST = 1 << 10;
	/**
	 * RendezVousService Mode
	 */
	int RDV_SERVER = 1 << 11;
	/**
	 * RendezVousService Client
	 */
	int RDV_CLIENT = 1 << 12;
	/**
	 * RendezVousService Ad-Hoc mode
	 */
	int RDV_AD_HOC = 1 << 13;
	/**
	 * HTTP2 (netty http tunnel) client
	 */
	int HTTP2_CLIENT = 1 << 14;
	/**
	 * HTTP2 (netty http tunnel) server
	 */
	int HTTP2_SERVER = 1 << 15;
	/**
	 * Default AD-HOC configuration
	 */
	int ADHOC_NODE = TCP_CLIENT | TCP_SERVER | IP_MULTICAST | RDV_AD_HOC | RELAY_OFF;
	/**
	 * Default Edge configuration
	 */
	int EDGE_NODE = TCP_CLIENT | TCP_SERVER | HTTP_CLIENT | HTTP2_CLIENT | IP_MULTICAST | RDV_CLIENT | RELAY_CLIENT;
	/**
	 * Default Rendezvous configuration
	 */
	int RDV_NODE = RDV_SERVER | TCP_CLIENT | TCP_SERVER | HTTP_SERVER | HTTP2_SERVER;
	/**
	 * Default Relay configuration
	 */
	int RELAY_NODE = RELAY_SERVER | TCP_CLIENT | TCP_SERVER | HTTP_SERVER | HTTP2_SERVER;

	/**
	 * Sets PlaformConfig Peer Description element
	 *
	 * @param description the peer description
	 */
	void setDescription(String description);

	/**
	 * Set the current directory for configuration and cache persistent store
	 * <p/>(default is $CWD/.jxta)
	 * <p/>
	 * <dt>Simple example :</dt>
	 * <pre>
	 *  <code>
	 *   //Create an application home
	 *   File appHome = new File(System.getProperty("JXTA_HOME", ".cache"));
	 *   //Create an instance home under the application home
	 *   File instanceHome = new File(appHome, instanceName);
	 *   jxtaConfig.setHome(instanceHome);
	 *   </code>
	 * </pre>
	 *
	 * @param home the new home value
	 * @see #getHome
	 */
	void setHome(File home);

	/**
	 * Returns the current directory for configuration and cache persistent
	 * store. This is the same location as returned by {@link #getStoreHome()}
	 * which is more general than this method.
	 *
	 * @return Returns the current home directory
	 * @see #setHome
	 */
	File getHome();

	/**
	 * Returns the location which will serve as the parent for all stored items
	 * used by JXTA.
	 *
	 * @return The location which will serve as the parent for all stored
	 *         items used by JXTA.
	 * @see net.jxta.peergroup.PeerGroup#getStoreHome()
	 */
	URI getStoreHome();

	/**
	 * Sets the location which will serve as the parent for all stored items
	 * used by JXTA.
	 *
	 * @param newHome new home directory URI
	 * @see net.jxta.peergroup.PeerGroup#getStoreHome()
	 */
	void setStoreHome(URI newHome);

	/**
	 * Toggles HTTP transport state
	 *
	 * @param enabled if true, enables HTTP transport
	 */
	void setHttpEnabled(boolean enabled);

	/**
	 * Toggles the HTTP transport server (incoming) mode
	 *
	 * @param incoming toggles HTTP transport server mode
	 */
	void setHttpIncoming(boolean incoming);

	/**
	 * Toggles the HTTP transport client (outgoing) mode
	 *
	 * @param outgoing toggles HTTP transport client mode
	 */
	void setHttpOutgoing(boolean outgoing);

	/**
	 * Sets the HTTP listening port (default 9901)
	 *
	 * @param port the new HTTP port value
	 */
	void setHttpPort(int port);

	/**
	 * Sets the HTTP interface Address to bind the HTTP transport to
	 * <p/>e.g. "192.168.1.1"
	 *
	 * @param address the new address value
	 */
	void setHttpInterfaceAddress(String address);

	/**
	 * Returns the HTTP interface Address
	 *
	 * @param address the HTTP interface address
	 */
	String getHttpInterfaceAddress();

	/**
	 * Sets the HTTP JXTA Public Address
	 * e.g. "192.168.1.1:9700"
	 *
	 * @param address   the HTTP transport public address
	 * @param exclusive determines whether an address is advertised exclusively
	 */
	void setHttpPublicAddress(String address, boolean exclusive);

	boolean isHttp2Enabled();

	void setHttp2Enabled(boolean enabled);

	boolean getHttp2IncomingStatus();

	void setHttp2Incoming(boolean enabled);

	boolean getHttp2OutgoingStatus();

	void setHttp2Outgoing(boolean enabled);

	int getHttp2Port();

	void setHttp2Port(int port);

	int getHttp2StartPort();

	void setHttp2StartPort(int startPort);

	int getHttp2EndPort();

	void setHttp2EndPort(int endPort);

	String getHttp2InterfaceAddress();

	void setHttp2InterfaceAddress(String address);

	String getHttp2PublicAddress();

	boolean isHttp2PublicAddressExclusive();

	void setHttp2PublicAddress(String address, boolean exclusive);

	/**
	 * Returns the HTTP JXTA Public Address
	 *
	 * @return exclusive determines whether an address is advertised exclusively
	 */
	String getHttpPublicAddress();

	/**
	 * Returns the HTTP JXTA Public Address exclusivity
	 *
	 * @return exclusive determines whether an address is advertised exclusively
	 */
	boolean isHttpPublicAddressExclusive();

	/**
	 * Sets the ID which will be used for new net peer group instances.
	 * <p/>
	 * <p/>By Setting an alternate infrastructure PeerGroup ID (aka NetPeerGroup),
	 * it prevents heterogeneous infrastructure PeerGroups from intersecting.
	 * <p/>This is highly recommended practice for application deployment
	 *
	 * @param id the new infrastructure PeerGroupID as a string
	 * @see net.jxta.peergroup.PeerGroupFactory#setNetPGID
	 */
	void setInfrastructureID(ID id);

	/**
	 * Sets the ID which will be used for new net peer group instances.
	 * <p/>
	 * <p/>By Setting an alternate infrastructure PeerGroup ID (aka NetPeerGroup),
	 * it prevents heterogeneous infrastructure PeerGroups from intersecting.
	 * <p/>This is highly recommended practice for application deployment
	 *
	 * @param idStr the new infrastructure PeerGroupID as a string
	 * @see net.jxta.peergroup.PeerGroupFactory#setNetPGID
	 */
	void setInfrastructureID(String idStr);

	/**
	 * Gets the ID which will be used for new net peer group instances.
	 * <p/>
	 *
	 * @return the infrastructure PeerGroupID as a string
	 */
	String getInfrastructureIDStr();

	/**
	 * Sets the infrastructure PeerGroup name meta-data
	 *
	 * @param name the Infrastructure PeerGroup name
	 * @see net.jxta.peergroup.PeerGroupFactory#setNetPGName
	 */
	void setInfrastructureName(String name);

	/**
	 * Gets the infrastructure PeerGroup name meta-data
	 *
	 * @return the Infrastructure PeerGroup name
	 */
	String getInfrastructureName();

	/**
	 * Sets the infrastructure PeerGroup description meta-data
	 *
	 * @param description the infrastructure PeerGroup description
	 * @see net.jxta.peergroup.PeerGroupFactory#setNetPGDesc
	 */
	void setInfrastructureDescriptionStr(String description);

	/**
	 * Returns the infrastructure PeerGroup description meta-data
	 *
	 * @return the infrastructure PeerGroup description meta-data
	 */
	String getInfrastructureDescriptionStr();

	/**
	 * Sets the infrastructure PeerGroup description meta-data
	 *
	 * @param description the infrastructure PeerGroup description
	 * @see net.jxta.peergroup.PeerGroupFactory#setNetPGDesc
	 */
	void setInfrastructureDesc(XMLElement<?> description);

	/**
	 * Sets the current node configuration mode.
	 * <p/>The default mode is EDGE, unless modified at construction time.
	 * A node configuration mode defined a preset configuration
	 * parameters based on a operating mode. i.e. an EDGE mode, enable
	 * client/server side tcp, multicast, client side http, RelayService
	 * client mode.
	 * <p/> Valid modes include EDGE, RDV_SERVER,
	 * RELAY_OFF, RELAY_CLIENT, RELAY_SERVER, PROXY_SERVER, or any combination
	 * of which.<p/> e.g. RDV_SERVER + RELAY_SERVER
	 *
	 * @param mode the new configuration mode
	 * @see #getMode
	 */
	void setMode(int mode);

	/**
	 * Returns the current configuration mode
	 * <p/>The default mode is EDGE, unless modified at construction time or through
	 * Method {@link NetworkConfigurator#setMode}.  A node configuration mode defined a preset configuration
	 * parameters based on a operating mode. i.e. an EDGE mode, enable
	 * client/server side tcp, multicast, client side http, RelayService
	 * client mode.
	 *
	 * @return mode  the current mode value
	 * @see #setMode
	 */
	int getMode();

	/**
	 * Sets the IP group multicast packet size
	 *
	 * @param size the new multicast packet
	 */
	void setMulticastSize(int size);

	/**
	 * Gets the IP group multicast packet size
	 *
	 * @return the multicast packet
	 */
	int getMulticastSize();

	/**
	 * Sets the IP group multicast address (default 224.0.1.85)
	 *
	 * @param mcastAddress the new multicast group address
	 * @see #setMulticastPort
	 */
	void setMulticastAddress(String mcastAddress);

	/**
	 * Gets the multicast network interface
	 *
	 * @return the multicast network interface, null if none specified
	 */
	String getMulticastInterface();

	/**
	 * Sets the multicast network interface
	 *
	 * @param interfaceAddress multicast network interface
	 */
	void setMulticastInterface(String interfaceAddress);

	/**
	 * Sets the IP group multicast port (default 1234)
	 *
	 * @param port the new IP group multicast port
	 * @see #setMulticastAddress
	 */
	void setMulticastPort(int port);

	/**
	 * Sets the group multicast thread pool size (default 10)
	 *
	 * @param size the new multicast thread pool size
	 */
	void setMulticastPoolSize(int size);

	/**
	 * Sets the node name
	 *
	 * @param name node name
	 */
	void setName(String name);

	/**
	 * Gets the node name
	 *
	 * @return node name
	 */
	String getName();

	/**
	 * Sets the Principal for the peer root certificate
	 *
	 * @param principal the new principal value
	 * @see #setPassword
	 * @see #getPrincipal
	 * @see #setPrincipal
	 */
	void setPrincipal(String principal);

	/**
	 * Gets the Principal for the peer root certificate
	 *
	 * @return principal  if a principal is set, null otherwise
	 * @see #setPassword
	 * @see #getPrincipal
	 * @see #setPrincipal
	 */
	String getPrincipal();

	/**
	 * Sets the public Certificate for this configuration.
	 *
	 * @param cert the new cert value
	 */
	void setCertificate(X509Certificate cert);

	/**
	 * Returns the public Certificate for this configuration.
	 *
	 * @return X509Certificate
	 */
	X509Certificate getCertificate();

	/**
	 * Sets the public Certificate chain for this configuration.
	 *
	 * @param certificateChain the new Certificate chain value
	 */
	void setCertificateChain(X509Certificate[] certificateChain);

	/**
	 * Gets the public Certificate chain for this configuration.
	 *
	 * @return X509Certificate chain
	 */
	X509Certificate[] getCertificateChain();

	/**
	 * Sets the Subject private key
	 *
	 * @param subjectPkey the subject private key
	 */
	void setPrivateKey(PrivateKey subjectPkey);

	/**
	 * Gets the Subject private key
	 *
	 * @return the subject private key
	 */
	PrivateKey getPrivateKey();

	/**
	 * Sets freestanding keystore location
	 *
	 * @param keyStoreLocation the absolute location of the freestanding keystore
	 */
	void setKeyStoreLocation(URI keyStoreLocation);

	/**
	 * Gets the freestanding keystore location
	 *
	 * @return the location of the freestanding keystore
	 */
	URI getKeyStoreLocation();

	/**
	 * Gets the authenticationType
	 *
	 * @return authenticationType the authenticationType value
	 */
	String getAuthenticationType();

	/**
	 * Sets the authenticationType
	 *
	 * @param authenticationType the new authenticationType value
	 */
	void setAuthenticationType(String authenticationType);

	/**
	 * Sets the password used to sign the private key of the root certificate
	 *
	 * @param password the new password value
	 * @see #setPassword
	 * @see #getPrincipal
	 * @see #setPrincipal
	 */
	void setPassword(String password);

	/**
	 * Gets the password used to sign the private key of the root certificate
	 *
	 * @return password  if a password is set, null otherwise
	 * @see #setPassword
	 * @see #getPrincipal
	 * @see #setPrincipal
	 */
	String getPassword();

	/**
	 * Sets the PeerID (by default, a new PeerID is generated).
	 * <p/>Note: Persist the PeerID generated, or use load()
	 * to avoid overridding a node's PeerID between restarts.
	 *
	 * @param peerid the new <code>net.jxta.peer.PeerID</code>
	 */
	void setPeerID(PeerID peerid);

	/**
	 * Gets the PeerID
	 *
	 * @return peerid  the <code>net.jxta.peer.PeerID</code> value
	 */
	PeerID getPeerID();

	/**
	 * Sets Rendezvous Seeding URI
	 *
	 * @param seedURI Rendezvous service seeding URI
	 */
	void addRdvSeedingURI(URI seedURI);

	/**
	 * Sets the RelayService maximum number of simultaneous relay clients
	 *
	 * @param relayMaxClients the new relayMaxClients value
	 */
	void setRelayMaxClients(int relayMaxClients);

	/**
	 * Sets the RelayService Seeding URI
	 * <p/>A seeding URI (when read) is expected to provide a list of
	 * physical endpoint addresse(s) to relay peers
	 *
	 * @param seedURI RelayService seeding URI
	 */
	void addRelaySeedingURI(URI seedURI);

	/**
	 * Sets the RendezVousService maximum number of simultaneous rendezvous clients
	 *
	 * @param rdvMaxClients the new rendezvousMaxClients value
	 */
	void setRendezvousMaxClients(int rdvMaxClients);

	/**
	 * Toggles TCP transport state
	 *
	 * @param enabled if true, enables TCP transport
	 */
	void setTcpEnabled(boolean enabled);

	/**
	 * Sets the TCP transport listening port (default 9701)
	 *
	 * @param port the new tcpPort value
	 */
	void setTcpPort(int port);

	/**
	 * Sets the lowest port on which the TCP Transport will listen if configured
	 * to do so. Valid values are <code>-1</code>, <code>0</code> and
	 * <code>1-65535</code>. The <code>-1</code> value is used to signify that
	 * the port range feature should be disabled. The <code>0</code> specifies
	 * that the Socket API dynamic port allocation should be used. For values
	 * <code>1-65535</code> the value must be equal to or less than the value
	 * used for end port.
	 *
	 * @param start the lowest port on which to listen.
	 */
	void setTcpStartPort(int start);

	/**
	 * Returns the highest port on which the TCP Transport will listen if
	 * configured to do so. Valid values are <code>-1</code>, <code>0</code> and
	 * <code>1-65535</code>. The <code>-1</code> value is used to signify that
	 * the port range feature should be disabled. The <code>0</code> specifies
	 * that the Socket API dynamic port allocation should be used. For values
	 * <code>1-65535</code> the value must be equal to or greater than the value
	 * used for start port.
	 *
	 * @param end the new TCP end port
	 */
	void setTcpEndPort(int end);

	/**
	 * Toggles TCP transport server (incoming) mode (default is on)
	 *
	 * @param incoming the new TCP server mode
	 */
	void setTcpIncoming(boolean incoming);

	/**
	 * Toggles TCP transport client (outgoing) mode (default is true)
	 *
	 * @param outgoing the new tcpOutgoing value
	 */
	void setTcpOutgoing(boolean outgoing);

	/**
	 * Sets the TCP transport interface address
	 * <p/>e.g. "192.168.1.1"
	 *
	 * @param address the TCP transport interface address
	 */
	void setTcpInterfaceAddress(String address);

	/**
	 * Sets the node public address
	 * <p/>e.g. "192.168.1.1:9701"
	 * <p/>This address is the physical address defined in a node's
	 * AccessPointAdvertisement.  This often required for NAT'd/FW nodes
	 *
	 * @param address   the TCP transport public address
	 * @param exclusive public address advertised exclusively
	 */
	void setTcpPublicAddress(String address, boolean exclusive);

	/**
	 * Toggles whether to use IP group multicast (default is true)
	 *
	 * @param multicastOn the new useMulticast value
	 */
	void setUseMulticast(boolean multicastOn);

	/**
	 * Determines whether to restrict RelayService leases to those defined in
	 * the seed list. In other words, only registered endpoint address seeds
	 * and seeds fetched from seeding URIs will be used.
	 * </p>WARNING: Disabling 'use only relay seed' will cause this peer to
	 * search and fetch RdvAdvertisements for use as relay candidates. Rdvs
	 * are not necessarily relays.
	 *
	 * @param useOnlyRelaySeeds restrict RelayService lease to seed list
	 */
	void setUseOnlyRelaySeeds(boolean useOnlyRelaySeeds);

	/**
	 * Determines whether to restrict RendezvousService leases to those defined in
	 * the seed list. In other words, only registered endpoint address seeds
	 * and seeds fetched from seeding URIs will be used.
	 *
	 * @param useOnlyRendezvouSeeds restrict RendezvousService lease to seed list
	 */
	void setUseOnlyRendezvousSeeds(boolean useOnlyRendezvouSeeds);

	/**
	 * Adds RelayService peer seed address
	 * <p/>A RelayService seed is defined as a physical endpoint address
	 * <p/>e.g. http://192.168.1.1:9700, or tcp://192.168.1.1:9701
	 *
	 * @param seedURI the relay seed URI
	 */
	void addSeedRelay(URI seedURI);

	/**
	 * Adds Rendezvous peer seed, physical endpoint address
	 * <p/>A RendezVousService seed is defined as a physical endpoint address
	 * <p/>e.g. http://192.168.1.1:9700, or tcp://192.168.1.1:9701
	 *
	 * @param seedURI the rendezvous seed URI
	 */
	void addSeedRendezvous(URI seedURI);

	/**
	 * Returns true if a PlatformConfig file exist under store home
	 *
	 * @return true if a PlatformConfig file exist under store home
	 */
	boolean exists();

	/**
	 * Sets the PeerID for this Configuration
	 *
	 * @param peerIdStr the new PeerID as a string
	 */
	void setPeerId(String peerIdStr);

	/**
	 * Sets the new RendezvousService seeding URI as a string.
	 * <p/>A seeding URI (when read) is expected to provide a list of
	 * physical endpoint address to rendezvous peers
	 *
	 * @param seedURIStr the new rendezvous seed URI as a string
	 */
	void addRdvSeedingURI(String seedURIStr);

	/**
	 * Sets the new RelayService seeding URI as a string.
	 * <p/>A seeding URI (when read) is expected to provide a list of
	 * physical endpoint address to relay peers
	 *
	 * @param seedURIStr the new RelayService seed URI as a string
	 */
	void addRelaySeedingURI(String seedURIStr);

	/**
	 * Sets the List relaySeeds represented as Strings
	 * <p/>A RelayService seed is defined as a physical endpoint address
	 * <p/>e.g. http://192.168.1.1:9700, or tcp://192.168.1.1:9701
	 *
	 * @param seeds the Set RelayService seed URIs as a string
	 */
	void setRelaySeedURIs(List<String> seeds);

	/**
	 * Sets the relaySeeds represented as Strings
	 * <p/>A seeding URI (when read) is expected to provide a list of
	 * physical endpoint address to relay peers
	 *
	 * @param seedURIs the List relaySeeds represented as Strings
	 */
	void setRelaySeedingURIs(Set<String> seedURIs);

	/**
	 * Clears the List of RelayService seeds
	 */
	void clearRelaySeeds();

	/**
	 * Clears the List of RelayService seeding URIs
	 */
	void clearRelaySeedingURIs();

	/**
	 * Sets the List of RendezVousService seeds represented as Strings
	 * <p/>A RendezvousService seed is defined as a physical endpoint address
	 * <p/>e.g. http://192.168.1.1:9700, or tcp://192.168.1.1:9701
	 *
	 * @param seeds the Set of rendezvousSeeds represented as Strings
	 */
	void setRendezvousSeeds(Set<String> seeds);

	/**
	 * Sets the List of RendezVousService seeding URIs represented as Strings.
	 * A seeding URI (when read) is expected to provide a list of
	 * physical endpoint address to rendezvous peers.
	 *
	 * @param seedingURIs the List rendezvousSeeds represented as Strings.
	 */
	void setRendezvousSeedingURIs(List<String> seedingURIs);

	/**
	 * Clears the list of RendezVousService seeds
	 */
	void clearRendezvousSeeds();

	/**
	 * Clears the list of RendezVousService seeding URIs
	 */
	void clearRendezvousSeedingURIs();

	/**
	 * Load a configuration from the specified store home uri
	 * <p/>
	 * e.g. file:/export/dist/EdgeConfig.xml, e.g. http://configserver.net/configservice?Edge
	 *
	 * @return The loaded configuration.
	 * @throws IOException          if an i/o error occurs
	 * @throws CertificateException if the MembershipService is invalid
	 */
	ConfigParams load() throws IOException, CertificateException;

	/**
	 * Loads a configuration from a specified uri
	 * <p/>
	 * e.g. file:/export/dist/EdgeConfig.xml, e.g. http://configserver.net/configservice?Edge
	 *
	 * @param uri the URI to PlatformConfig
	 * @return The loaded configuration.
	 * @throws IOException          if an i/o error occurs
	 * @throws CertificateException if the MemebershipService is invalid
	 */
	ConfigParams load(URI uri) throws IOException, CertificateException;

	/**
	 * Persists a PlatformConfig advertisement under getStoreHome()+"/PlaformConfig"
	 * <p/>
	 * Home may be overridden by a call to setHome()
	 *
	 * @throws IOException If there is a failure saving the PlatformConfig.
	 * @see #load
	 */
	void save() throws IOException, ConfiguratorException;

	/**
	 * Returns a PlatformConfig which represents a platform configuration.
	 * <p/>Fine tuning is achieved through accessing each configured advertisement
	 * and achieved through accessing each configured advertisement and modifying
	 * each object directly.
	 *
	 * @return the PeerPlatformConfig Advertisement
	 * @throws net.jxta.exception.ConfiguratorException
	 */
	ConfigParams getPlatformConfig() throws ConfiguratorException;

	/**
	 * Indicates whether Http is enabled
	 *
	 * @return true if Http is enabled, else returns false
	 * @see #setHttpEnabled
	 */
	boolean isHttpEnabled();

	/**
	 * Retrieves the Http incoming status
	 *
	 * @return true if Http incomming status is enabled, else returns false
	 * @see #setHttpIncoming
	 */
	boolean getHttpIncomingStatus();

	/**
	 * Retrieves the Http outgoing status
	 *
	 * @return true if Http outgoing status is enabled, else returns false
	 * @see #setHttpOutgoing
	 */
	boolean getHttpOutgoingStatus();

	/**
	 * Retrieves the Http port
	 *
	 * @return the current Http port
	 * @see #setHttpPort
	 */
	int getHttpPort();

	/**
	 * Retrieves the current infrastructure ID
	 *
	 * @return the current infrastructure ID
	 * @see #setInfrastructureID
	 */
	ID getInfrastructureID();

	/**
	 * Retrieves the current multicast address
	 *
	 * @return the current multicast address
	 * @see #setMulticastAddress
	 */
	String getMulticastAddress();

	/**
	 * Retrieves the current multicast port
	 *
	 * @return the current mutlicast port
	 * @see #setMulticastPort
	 */
	int getMulticastPort();

	/**
	 * Gets the group multicast thread pool size
	 *
	 * @return multicast thread pool size
	 */
	int getMulticastPoolSize();

	/**
	 * Indicates whether tcp is enabled
	 *
	 * @return true if tcp is enabled, else returns false
	 * @see #setTcpEnabled
	 */
	boolean isTcpEnabled();

	/**
	 * Retrieves the current tcp end port
	 *
	 * @return the current tcp port
	 * @see #setTcpEndPort
	 */
	int getTcpEndport();

	/**
	 * Retrieves the Tcp incoming status
	 *
	 * @return true if tcp incoming is enabled, else returns false
	 * @see #setTcpIncoming
	 */
	boolean getTcpIncomingStatus();

	/**
	 * Retrieves the Tcp outgoing status
	 *
	 * @return true if tcp outcoming is enabled, else returns false
	 * @see #setTcpOutgoing
	 */
	boolean getTcpOutgoingStatus();

	/**
	 * Retrieves the Tcp interface address
	 *
	 * @return the current tcp interface address
	 * @see #setTcpInterfaceAddress
	 */
	String getTcpInterfaceAddress();

	/**
	 * Retrieves the current Tcp port
	 *
	 * @return the current tcp port
	 * @see #setTcpPort
	 */
	int getTcpPort();

	/**
	 * Retrieves the current Tcp public address
	 *
	 * @return the current tcp public address
	 * @see #setTcpPublicAddress
	 */
	String getTcpPublicAddress();

	/**
	 * Indicates whether the current Tcp public address is exclusive
	 *
	 * @return true if the current tcp public address is exclusive, else returns false
	 * @see #setTcpPublicAddress
	 */
	boolean isTcpPublicAddressExclusive();

	/**
	 * Retrieves the current Tcp start port
	 *
	 * @return the current tcp start port
	 * @see #setTcpStartPort
	 */
	int getTcpStartPort();

	/**
	 * Retrieves the multicast use status
	 *
	 * @return true if multicast is enabled, else returns false
	 * @see #setUseMulticast
	 */
	boolean getMulticastStatus();

	/**
	 * Retrieves the use relay seeds only status
	 *
	 * @return true if only relay seeds are used, else returns false
	 * @see #setUseOnlyRelaySeeds
	 */
	boolean getUseOnlyRelaySeedsStatus();

	/**
	 * Retrieves the use rendezvous seeds only status
	 *
	 * @return true if only rendezvous seeds are used, else returns false
	 * @see #setUseOnlyRendezvousSeeds
	 */
	boolean getUseOnlyRendezvousSeedsStatus();

	/**
	 * Retrieves the RendezVousService maximum number of simultaneous rendezvous clients
	 *
	 * @return the RendezVousService maximum number of simultaneous rendezvous clients
	 * @see #setRendezvousMaxClients
	 */
	int getRendezvousMaxClients();

	/**
	 * Retrieves the RelayVousService maximum number of simultaneous relay clients
	 *
	 * @return the RelayService maximum number of simultaneous relay clients
	 * @see #setRelayMaxClients
	 */
	int getRelayMaxClients();

	/**
	 * Retrieves the rendezvous seedings
	 *
	 * @return the array of rendezvous seeding URL
	 * @see #addRdvSeedingURI
	 */
	URI[] getRdvSeedingURIs();

	/**
	 * Retrieves the rendezvous seeds
	 *
	 * @return the array of rendezvous seeds URL
	 * @see #addRdvSeedURI
	 */
	URI[] getRdvSeedURIs();

	/**
	 * Retrieves the relay seeds
	 *
	 * @return the array of relay seeds URL
	 * @see #addRelaySeedURI
	 */
	URI[] getRelaySeedURIs();

	/**
	 * Retrieves the relay seeds
	 *
	 * @return the array of rendezvous seed URL
	 * @see #addRelaySeedingURI
	 */
	URI[] getRelaySeedingURIs();

}