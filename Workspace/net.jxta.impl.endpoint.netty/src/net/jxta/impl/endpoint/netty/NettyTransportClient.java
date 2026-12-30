package net.jxta.impl.endpoint.netty;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.group.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.GlobalEventExecutor;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.EndpointService;
import net.jxta.endpoint.MessageSender;
import net.jxta.endpoint.Messenger;
import net.jxta.endpoint.MessengerEventListener;
import net.jxta.core.logging.Logger;
import net.jxta.core.logging.Logging;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;
import net.jxta.peergroup.PeerGroupID;

/**
 * Client side of a netty based transport. Responsible for initiating outgoing connections.
 *
 * @author Iain McGinniss (iain.mcginniss@onedrum.com)
 */
public class NettyTransportClient implements MessageSender, TransportClientComponent {

    private final class ClientConnectionRegistrationHandler implements NettyChannelRegistry {
        public EndpointAddress directedAt;
        public EndpointAddress logicalEndpointAddress;
        public CountDownLatch latch = new CountDownLatch(1);

        public void newConnection(Channel channel, EndpointAddress directedAt, EndpointAddress logicalEndpointAddress) {
            this.directedAt = directedAt;
            this.logicalEndpointAddress = logicalEndpointAddress;
            latch.countDown();
        }
    }

    private static final Logger LOG = Logging.getLogger(NettyTransportClient.class.getName());

    private EndpointAddress localAddress;

    private PeerGroup group;
    private PeerGroupID homeGroupID;
    private PeerID localPeerID;
    private EndpointService endpointService;
    private MessengerEventListener messageEventListener;
    private AddressTranslator addrTranslator;

    private ChannelGroup channels;
    private final boolean webSocket;
    private final EventLoopGroup loops = new MultiThreadIoEventLoopGroup(2, NioIoHandler.newFactory());
    private ChannelGroupFuture closeChannelsFuture;
    private AtomicBoolean started;
    private AtomicBoolean stopping;

    private EndpointAddress returnAddress;

    public NettyTransportClient(boolean webSocket, AddressTranslator addrTranslator, PeerGroup group, EndpointAddress returnAddress) {
        this.started = new AtomicBoolean(false);
        this.stopping = new AtomicBoolean(false);
        this.webSocket = webSocket;
        this.channels = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE, true);
        this.addrTranslator = addrTranslator;
        this.returnAddress = returnAddress;

        localAddress = returnAddress;

        this.group = group;
        this.homeGroupID = group.getPeerGroupID();
        this.localPeerID = group.getPeerID();

    }

    public boolean start(EndpointService endpointService) {
        this.endpointService = endpointService;
        messageEventListener = endpointService.addMessageTransport(this);

        if(messageEventListener == null) {
            return false;
        }

        started.set(true);
        return true;
    }

    public synchronized void beginStop() {
        if (stopping.compareAndSet(false, true)) {
            started.set(false);
            closeChannelsFuture = channels.close();
        }
    }

    public synchronized void stop() {
        beginStop();
        closeChannelsFuture.awaitUninterruptibly();
        loops.shutdownGracefully(0, 5, TimeUnit.SECONDS).syncUninterruptibly();
        if (messageEventListener != null) endpointService.removeMessageTransport(this);
        messageEventListener = null;
        endpointService = null;
    }

    public Messenger getMessenger(EndpointAddress dest) {
//    public Messenger getMessenger(EndpointAddress dest, Object hint) {

        if(!started.get()) {

            Logging.logCheckedWarning(LOG, "Request to get messenger for ", dest.toString(), " when netty transport client stopped or never started");
            return null;

        }

        Logging.logCheckedInfo(LOG, "processing request to open connection to ", dest);

        ClientConnectionRegistrationHandler clientRegistry = new ClientConnectionRegistrationHandler();

        Bootstrap bootstrap = new Bootstrap().group(loops).channel(NioSocketChannel.class);
        bootstrap.handler(new NettyTransportChannelPipelineFactory(group, localPeerID, channels, webSocket, clientRegistry, addrTranslator, dest, returnAddress));

        ChannelFuture connectFuture = bootstrap.connect(addrTranslator.toSocketAddress(dest));

        try {

            if(!connectFuture.await(5000L, TimeUnit.MILLISECONDS)) {
                connectFuture.channel().close();
                if(Logging.SHOW_INFO && LOG.isInfoEnabled()) {
                    LOG.infoParams("Netty transport for protocol {} failed to connect to {} within acceptable time",
                            new Object[] { addrTranslator.getProtocolName(), dest });
                }
                return null;
            }
        } catch(InterruptedException e) {

            Logging.logCheckedWarning(LOG, "Interrupted while waiting for connection to ", dest, " to be established");
            connectFuture.channel().close();
            Thread.currentThread().interrupt();
            return null;
        }

        if(!connectFuture.isSuccess()) {

            if(Logging.SHOW_INFO && LOG.isInfoEnabled()) {
                Throwable cause = connectFuture.cause();
                String causeString = (cause != null) ? cause.getMessage() : "cause unknown";
				String message = String.format("Netty transport for protocol %s failed to connect to %s - %s", addrTranslator.getProtocolName(), dest, causeString);
                LOG.info(message);
            }

            return null;

        }

        boolean established = false;

        try {

            established = clientRegistry.latch.await(15L, TimeUnit.SECONDS);

        } catch(InterruptedException e) {

            Thread.currentThread().interrupt();
            Logging.logCheckedWarning(LOG, "Interrupted while waiting for connection handover\n", e);

        }

        if(!established || stopping.get() || !connectFuture.channel().isActive()) {

            Logging.logCheckedWarning(LOG, "Connection handover timed out - either remote host was not a valid JXTA peer or did not respond on time");
            connectFuture.channel().close();
            return null;

        }

        if(Logging.SHOW_INFO && LOG.isInfoEnabled()) {
            LOG.infoParams("succeeded in connecting to {}, remote peer has logical address {}", new Object[] { dest, clientRegistry.logicalEndpointAddress });
        }

        // return new NettyMessenger(connectFuture.channel(), homeGroupID, localPeerID, clientRegistry.directedAt, clientRegistry.logicalEndpointAddress, endpointService);
        return new AsynchronousNettyMessenger(connectFuture.channel(), homeGroupID, localPeerID, clientRegistry.directedAt, clientRegistry.logicalEndpointAddress, endpointService);
    }

    public boolean allowsRouting() {
        return true;
    }

    public EndpointAddress getPublicAddress() {
        return localAddress;
    }

    public boolean isConnectionOriented() {
        return true;
    }

    @Deprecated
    public boolean ping(EndpointAddress addr) {
        throw new RuntimeException("ping is deprecated, do not use!");
    }

    public EndpointService getEndpointService() {
        return endpointService;
    }

    public String getProtocolName() {
        return addrTranslator.getProtocolName();
    }

}
