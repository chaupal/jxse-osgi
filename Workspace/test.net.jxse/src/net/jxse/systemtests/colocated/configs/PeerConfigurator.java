package net.jxse.systemtests.colocated.configs;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import net.jxta.exception.JxtaException;
import net.jxta.impl.platform.JxtaApplication;
import net.jxta.core.platform.INetworkConfigurator;
import net.jxta.core.platform.INetworkManager;
import net.jxta.core.platform.INetworkManager.ConfigMode;

/**
 * Helper class to quickly set up peers for tests
 */
public class PeerConfigurator {

    // Concurrent JVMs can reserve distinct loopback port ranges for their peers.
    private static int testPort(int port) {
        return port <= 0 ? port : port + Integer.getInteger("jxse.test.portOffset", 0);
    }

	/**
	 * Configures the most important properties of the three main transports (TCP, HTTP legacy, and HTTP 2).
	 * 
	 * @param man the network manager of the peer to configure
	 * @param tcpOn whether TCP should be enabled
	 * @param tcpPort what port the peer should listen on for TCP connections. Set to -1 to disable incoming connections.
	 * @param httpOn whether HTTP should be enabled
	 * @param httpPort what port the peer should listen on for HTTP legacy connections. Set to -1 to disable incoming connections.
	 * @param http2On whether HTTP2 should be enabled
	 * @param http2Port what port the peer should listen on for HTTP2 connections. Set to -1 to disable incoming connections.
	 */
	public static void configureTransports(INetworkManager man, boolean tcpOn, int tcpPort, boolean httpOn, int httpPort, boolean http2On, int http2Port) throws IOException {
		INetworkConfigurator configurator = man.getConfigurator();
		
		configurator.setTcpEnabled(tcpOn);
		configurator.setTcpIncoming(tcpPort != -1);
		configurator.setTcpInterfaceAddress("127.0.0.1");
		configurator.setTcpOutgoing(true);
		configurator.setTcpPort(testPort(tcpPort));

		configurator.setHttpEnabled(httpOn);
		configurator.setHttpIncoming(httpPort != -1);
		configurator.setHttpInterfaceAddress("127.0.0.1");
		configurator.setHttpOutgoing(true);
		configurator.setHttpPort(testPort(httpPort));
		
		configurator.setHttp2Enabled(http2On);
		configurator.setHttp2Incoming(http2Port != -1);
		configurator.setHttp2InterfaceAddress("127.0.0.1");
		configurator.setHttp2Outgoing(true);
		configurator.setHttp2Port(testPort(http2Port));
	}
	
	/**
	 * Configure a peer to exclusively use the TCP transport.
	 * @param man the network manager of the peer to configure
	 * @param tcpPort what port the peer should listen on for TCP connections. Set to -1 to disable incoming connections.
	 */
	public static void configureTcpOnly(INetworkManager man, int tcpPort) throws IOException {
		configureTransports(man, true, tcpPort, false, -1, false, -1);
	}
	
	/**
	 * Configure a peer to exclusively use the HTTP legacy transport.
	 * @param man the network manager of the peer to configure
	 * @param tcpPort what port the peer should listen on for HTTP connections. Set to -1 to disable incoming connections.
	 */
	public static void configureHttpOnly(INetworkManager man, int httpPort) throws IOException {
		configureTransports(man, false, -1, true, httpPort, false, -1);
	}
	
	/**
	 * Configure a peer to exclusively use the HTTP2 transport.
	 * @param man the network manager of the peer to configure
	 * @param tcpPort what port the peer should listen on for HTTP2 connections. Set to -1 to disable incoming connections.
	 */
	public static void configureHttp2Only(INetworkManager man, int http2Port) throws IOException {
		configureTransports(man, false, -1, false, -1, true, http2Port);
	}
	
	/**
	 * Configures whether or not the peer should attempt to discover other resources locally,
	 * or only use the configured rendezvous for this purpose.
	 * 
	 * @param isolated when set to true, only the configured rendezvous should be used.
	 */
	public static void configureIsolation(INetworkManager man, boolean isolated) throws IOException {
		INetworkConfigurator configurator = man.getConfigurator();
		configurator.setUseMulticast(!isolated);
		configurator.setUseOnlyRelaySeeds(isolated);
		configurator.setUseOnlyRendezvousSeeds(isolated);
	}

	/**
	 * Acquires the list of transport addresses that the relay will expose.
	 */
	public static List<URI> getRelayAddresses(INetworkManager relayManager) throws IOException {
		ArrayList<URI> addresses = new ArrayList<URI>(3);
		INetworkConfigurator configurator = relayManager.getConfigurator();
		
		if(configurator.isTcpEnabled() && configurator.getTcpIncomingStatus()) {
			String tcpInterfaceAddress = withDefault(configurator.getTcpInterfaceAddress(), "127.0.0.1");
			addresses.add(URI.create("tcp://" + tcpInterfaceAddress + ":" + configurator.getTcpPort()));
		}
		
		if(configurator.isHttpEnabled() && configurator.getHttpIncomingStatus()) {
			String httpInterfaceAddress = withDefault(configurator.getHttpInterfaceAddress(), "127.0.0.1");
			addresses.add(URI.create("http://" + httpInterfaceAddress + ":" + configurator.getHttpPort()));
		}
		
		if(configurator.isHttp2Enabled() && configurator.getHttp2IncomingStatus()) {
			String http2InterfaceAddress = withDefault(configurator.getHttp2InterfaceAddress(), "127.0.0.1");
			addresses.add(URI.create("http2://" + http2InterfaceAddress + ":" + configurator.getHttp2Port()));
		}
		
		return addresses;
	}
	
	private static String withDefault(String str, String defaultVal) {
		if(str == null) {
			return defaultVal;
		}
		
		return str;
	}

	/**
	 * Configures a peer with knowledge of a particular rendesvous/relay peer's transport addresses.
	 */
	public static void configureRelayClient(INetworkManager clientMan, INetworkManager rdvRelayMan) throws IOException {
		INetworkConfigurator clientConfig = clientMan.getConfigurator();
		
		for(URI rdvRelayAddr : getRelayAddresses(rdvRelayMan)) {
			clientConfig.addSeedRelay(rdvRelayAddr);
			clientConfig.addSeedRendezvous(rdvRelayAddr);
		}
	}
	
	public static INetworkManager createTcpRdvRelayPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureTcpOnly(man, port);
		configureIsolation(man, true);
		return man;
	}
	
	public static INetworkManager createHttpRdvRelayPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
//		/NetworkManager man = new NetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttpOnly(man, port);
		configureIsolation(man, true);
		return man;
	}
	
	public static INetworkManager createHttp2RdvRelayPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.RENDEZVOUS_RELAY, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttp2Only(man, port);
		configureIsolation(man, true);
		return man;
	}
	
	public static INetworkManager createTcpClientPeer(String name, INetworkManager relay, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureTcpOnly(man, -1);
		configureIsolation(man, true);
		configureRelayClient(man, relay);
		
		return man;
	}
	
	public static INetworkManager createHttpClientPeer(String name, INetworkManager relay, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttpOnly(man, -1);
		configureIsolation(man, true);
		configureRelayClient(man, relay);	
		return man;
	}
	
	public static INetworkManager createHttp2ClientPeer(String name, INetworkManager relay, java.io.File tempFolder) throws IOException, JxtaException {
//		/NetworkManager man = new NetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.EDGE, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttp2Only(man, -1);
		configureIsolation(man, true);
		configureRelayClient(man, relay);	
		return man;
	}
	
	public static INetworkManager createTcpAdhocPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureTcpOnly(man, port);
		configureIsolation(man, false);	
		return man;
	}
	
	public static INetworkManager createHttpAdhocPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttpOnly(man, port);
		configureIsolation(man, false);		
		return man;
	}
	
	public static INetworkManager createHttp2AdhocPeer(String name, int port, java.io.File tempFolder) throws IOException, JxtaException {
		//NetworkManager man = new NetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
        INetworkManager man = JxtaApplication.getNetworkManager(ConfigMode.ADHOC, name, java.nio.file.Files.createDirectory(tempFolder.toPath().resolve(name)).toFile().toURI());
		configureHttp2Only(man, port);
		configureIsolation(man, false);		
		return man;
	}
}
