package net.jxta.impl.endpoint.netty;

import io.netty.channel.Channel;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.group.ChannelGroup;
import java.util.concurrent.atomic.AtomicBoolean;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;

public class NettyTransportChannelPipelineFactory extends ChannelInitializer<Channel> {

	private PeerID localPeerId;
	private final ChannelGroup channels;
    private final boolean webSocket;
	private NettyChannelRegistry registry;
	private AtomicBoolean acceptConnectionFlag;
    private AddressTranslator addrTranslator;
    private EndpointAddress returnAddress;
    private EndpointAddress remoteAddress;

    private PeerGroup peerGroup;

	public NettyTransportChannelPipelineFactory(PeerGroup peerGroup, PeerID localPeerId, ChannelGroup channels, boolean webSocket, NettyChannelRegistry registry, AddressTranslator addrTranslator, EndpointAddress remoteAddress, EndpointAddress returnAddress) {
		this(peerGroup, localPeerId, channels, webSocket, registry, addrTranslator, new AtomicBoolean(true), remoteAddress, returnAddress);
	}

	public NettyTransportChannelPipelineFactory(PeerGroup peerGroup, PeerID localPeerId, ChannelGroup channels, boolean webSocket, NettyChannelRegistry registry, AddressTranslator addrTranslator, AtomicBoolean acceptConnectionFlag, EndpointAddress remoteAddress, EndpointAddress returnAddress) {
		this.peerGroup = peerGroup;
		this.localPeerId = localPeerId;
		this.channels = channels;
        this.webSocket = webSocket;
		this.registry = registry;
		this.acceptConnectionFlag = acceptConnectionFlag;
		this.addrTranslator = addrTranslator;
		this.remoteAddress = remoteAddress;
		this.returnAddress = returnAddress;
	}

	@Override
    protected void initChannel(Channel channel) {
        channels.add(channel);
        if (!acceptConnectionFlag.get()) {
            channel.close();
            return;
        }
        ChannelPipeline pipeline = channel.pipeline();
        if (webSocket) WebSocketTunnel.install(pipeline, remoteAddress);
        pipeline.addLast(new JxtaProtocolHandler(addrTranslator, localPeerId, remoteAddress, returnAddress));
        pipeline.addLast(new JxtaMessageEncoder(peerGroup));
        pipeline.addLast(new JxtaMessageDecoder(peerGroup));
        pipeline.addLast(MessageDispatchHandler.NAME, new MessageDispatchHandler(registry));
    }
}
