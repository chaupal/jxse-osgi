package net.jxta.impl.endpoint.netty;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.codec.MessageToMessageCodec;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.*;
import java.net.URI;
import java.util.List;
import net.jxta.endpoint.EndpointAddress;

/** Carry the JXTA byte stream over an HTTP/1.1 WebSocket upgrade. */
final class WebSocketTunnel extends MessageToMessageCodec<WebSocketFrame, ByteBuf> {
    private static final String PATH = "/jxse";
    private static final String PROTOCOL = "jxse.binary.v1";
    private static final int CHUNK = 65536;

    static void install(ChannelPipeline pipeline, EndpointAddress remote) {
        if (remote == null) {
            pipeline.addLast(new HttpServerCodec(), new HttpObjectAggregator(8192),
                new WebSocketServerProtocolHandler(WebSocketServerProtocolConfig.newBuilder()
                    .websocketPath(PATH).subprotocols(PROTOCOL).maxFramePayloadLength(CHUNK)
                    .handshakeTimeoutMillis(5000).build()));
        } else {
            URI uri = URI.create("ws://" + remote.getProtocolAddress() + PATH);
            pipeline.addLast(new HttpClientCodec(), new HttpObjectAggregator(8192),
                new WebSocketClientProtocolHandler(WebSocketClientProtocolConfig.newBuilder()
                    .webSocketUri(uri).subprotocol(PROTOCOL).maxFramePayloadLength(CHUNK)
                    .handshakeTimeoutMillis(5000).build()));
        }
        pipeline.addLast(new WebSocketTunnel());
    }

    @Override public void channelActive(ChannelHandlerContext ctx) {
        // Delay the JXTA welcome until HTTP negotiation has completed.
    }

    @Override public void userEventTriggered(ChannelHandlerContext ctx, Object event) {
        if (event instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
            if (!PROTOCOL.equals(((WebSocketServerProtocolHandler.HandshakeComplete) event).selectedSubprotocol())) {
                ctx.close();
                return;
            }
            ctx.fireChannelActive();
        } else if (event == WebSocketClientProtocolHandler.ClientHandshakeStateEvent.HANDSHAKE_COMPLETE) {
            ctx.fireChannelActive();
        }
        ctx.fireUserEventTriggered(event);
    }

    @Override protected void encode(ChannelHandlerContext ctx, ByteBuf data, List<Object> out) {
        while (data.isReadable()) {
            out.add(new BinaryWebSocketFrame(data.readRetainedSlice(Math.min(CHUNK, data.readableBytes()))));
        }
    }

    @Override protected void decode(ChannelHandlerContext ctx, WebSocketFrame frame, List<Object> out) {
        if (frame instanceof BinaryWebSocketFrame || frame instanceof ContinuationWebSocketFrame) {
            out.add(frame.content().retain());
        } else {
            ctx.close();
        }
    }
}
