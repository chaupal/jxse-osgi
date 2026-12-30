package net.jxta.impl.endpoint.netty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.group.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.GlobalEventExecutor;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.EndpointService;
import net.jxta.endpoint.MessageReceiver;
import net.jxta.endpoint.MessengerEvent;
import net.jxta.endpoint.MessengerEventListener;
import net.jxta.exception.PeerGroupException;
import net.jxta.core.logging.Logger;
import net.jxta.core.logging.Logging;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;
import net.jxta.peergroup.PeerGroupID;

/**
 * The server side of a netty based transport. Responsible for accepting remote connections and making
 * the endpoint service aware of these asynchronously.
 *
 * @author Iain McGinniss (iain.mcginniss@onedrum.com)
 */
public class NettyTransportServer implements NettyChannelRegistry, MessageReceiver, TransportServerComponent {

    private static final Logger LOG = Logging.getLogger(NettyTransportServer.class.getName());

    private ServerBootstrap serverBootstrap;
    private Channel serverChannel;
    private EndpointService endpointService;

    private AtomicBoolean started = new AtomicBoolean(false);
    private PeerGroup group;
    private PeerGroupID homeGroupID;
    private PeerID localPeerID;

    private MessengerEventListener listener;
    private List<EndpointAddress> publicAddresses;

    private AddressTranslator addrTranslator;

    private ChannelGroup channels;

    private final boolean webSocket;
    private final EventLoopGroup loops = new MultiThreadIoEventLoopGroup(2, NioIoHandler.newFactory());

    private ChannelGroupFuture closeChannelsFuture;

    private List<EndpointAddress> boundAddresses;

    public NettyTransportServer(boolean webSocket, AddressTranslator addrTranslator, final PeerGroup group) {
        this.webSocket = webSocket;
        this.channels = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE, true);
        this.group = group;
        this.homeGroupID = group.getPeerGroupID();
        this.localPeerID = group.getPeerID();
        this.addrTranslator = addrTranslator;
        serverBootstrap = new ServerBootstrap().group(loops).channel(NioServerSocketChannel.class);

    }

    public void init(List<? extends SocketAddress> potentialBindpoints, EndpointAddress publicAddress, boolean usePublicOnly) throws PeerGroupException {
        serverBootstrap.childHandler(new NettyTransportChannelPipelineFactory(group, localPeerID, channels, webSocket, this, addrTranslator, started, null, publicAddress));
        SocketAddress chosenAddress = bindServerChannel(potentialBindpoints);

        if(serverChannel == null) {

            Logging.logCheckedWarning(LOG, "Failed to bind to any of the addresses in the configured range");
            throw new PeerGroupException("Failed to bind to any address in the configured range");

        }

        boundAddresses = Collections.unmodifiableList(addrTranslator.translateToExternalAddresses(chosenAddress));
        if(usePublicOnly) {

            if(publicAddress == null) {

                Logging.logCheckedWarning(LOG, "Instructed to use public address only, but no public address specified! Using all bound addresses instead");
                publicAddresses = new ArrayList<EndpointAddress>(boundAddresses);

            } else {

                publicAddresses = new ArrayList<EndpointAddress>(1);
                publicAddresses.add(publicAddress);

            }

        } else {
            int size = boundAddresses.size() + ((publicAddress != null) ? 1 : 0);
            publicAddresses = new ArrayList<EndpointAddress>(size);
            if(publicAddress != null) {
                publicAddresses.add(publicAddress);
            }
            publicAddresses.addAll(boundAddresses);
        }
    }

    private SocketAddress bindServerChannel(List<? extends SocketAddress> potentialBindpoints) {

        for(SocketAddress nextBP : potentialBindpoints) {

            ChannelFuture bind = serverBootstrap.bind(nextBP).awaitUninterruptibly();
            if (bind.isSuccess()) {
                serverChannel = bind.channel();
                channels.add(serverChannel);
                return serverChannel.localAddress();
            }
            bind.channel().close();
            Logging.logCheckedInfo(LOG, "Could not bind ", nextBP, ": ", bind.cause());
        }
        stop();
        return null;
    }

    public boolean start(EndpointService endpointService) throws IllegalStateException {
        if(started.get()) {
            throw new IllegalStateException("already started");
        }

        this.endpointService = endpointService;
        listener = endpointService.addMessageTransport(this);

        if(listener == null) {

            Logging.logCheckedError(LOG, "Transport registration failed for netty transport server, protocol=", addrTranslator.getProtocolName());
            return false;

        }

        started.set(true);
        return true;
    }

    public void beginStop() {

        if(!started.compareAndSet(true, false)) {

            Logging.logCheckedWarning(LOG, "Netty transport server for protocol ", addrTranslator.getProtocolName(), " already stopped or never started!");
            return;

        }

        closeChannelsFuture = channels.close();
    }

    public void stop() throws IllegalStateException {
        started.set(false);
        if (closeChannelsFuture == null) closeChannelsFuture = channels.close();
        closeChannelsFuture.awaitUninterruptibly();

        serverChannel = null;
        if (listener != null) endpointService.removeMessageTransport(this);
        listener = null;
        loops.shutdownGracefully(0, 5, java.util.concurrent.TimeUnit.SECONDS).syncUninterruptibly();
    }

    public void newConnection(Channel channel, EndpointAddress directedAt, EndpointAddress logicalEndpointAddress) {
        // EndpointAddress localAddr = addrTranslator.toEndpointAddress(channel.getLocalAddress(), serverChannel.getLocalAddress());
        // NettyMessenger messenger = new NettyMessenger(channel, homeGroupID, localPeerID, directedAt, logicalEndpointAddress, endpointService);
	    AsynchronousNettyMessenger messenger = new AsynchronousNettyMessenger(channel, homeGroupID, localPeerID, directedAt, logicalEndpointAddress, endpointService);
	    listener.messengerReady(new MessengerEvent(this, messenger, messenger.getDestinationAddress()));
	}

    public Iterator<EndpointAddress> getPublicAddresses() {
        return publicAddresses.iterator();
    }

    public EndpointService getEndpointService() {
        return endpointService;
    }

    public String getProtocolName() {
        return addrTranslator.getProtocolName();
    }

    public boolean isStarted() {
        return started.get();
    }

    /**
     * @return the physically bound addresses for this transport, as opposed to those which are
     * broadcasted to external peers.
     */
    public List<EndpointAddress> getBoundAddresses() {
        return boundAddresses;
    }
}
