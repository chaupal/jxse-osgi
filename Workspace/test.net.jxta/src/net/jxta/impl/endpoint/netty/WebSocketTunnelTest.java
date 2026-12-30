package net.jxta.impl.endpoint.netty;

import static org.junit.jupiter.api.Assertions.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.charset.StandardCharsets;
import net.jxta.endpoint.EndpointAddress;
import org.junit.jupiter.api.Test;

class WebSocketTunnelTest {
    private EmbeddedChannel open(EndpointAddress remote) {
        return new EmbeddedChannel(new ChannelInitializer<Channel>() {
            @Override protected void initChannel(Channel ch) {
                WebSocketTunnel.install(ch.pipeline(), remote);
            }
        });
    }

    private ByteBuf drain(EmbeddedChannel channel) {
        ByteBuf data = Unpooled.buffer();
        for (ByteBuf part; (part = channel.readOutbound()) != null;) {
            try { data.writeBytes(part); } finally { part.release(); }
        }
        return data;
    }

    @Test void upgradeAndExchangeBinaryData() {
        EmbeddedChannel server = open(null);
        EmbeddedChannel client = open(new EndpointAddress("http2://127.0.0.1:8080"));
        try {
            ByteBuf request = drain(client);
            String headers = request.toString(StandardCharsets.US_ASCII);
            server.writeInbound(request);
            assertTrue(headers.startsWith("GET /jxse HTTP/1.1"));
            assertTrue(headers.contains("jxse.binary.v1"));
            ByteBuf response = drain(server);
            String status = response.toString(StandardCharsets.US_ASCII);
            client.writeInbound(response);
            assertTrue(status.startsWith("HTTP/1.1 101 "));
            client.writeOutbound(Unpooled.buffer().writeZero(65536).writeInt(42));
            server.writeInbound(drain(client));
            ByteBuf first = server.readInbound();
            try { assertEquals(65536, first.readableBytes()); } finally { first.release(); }
            ByteBuf next = server.readInbound();
            try { assertEquals(42, next.readInt()); } finally { next.release(); }
            server.writeOutbound(Unpooled.buffer().writeInt(43));
            client.writeInbound(drain(server));
            ByteBuf reply = client.readInbound();
            try { assertEquals(43, reply.readInt()); } finally { reply.release(); }
        } finally {
            client.finishAndReleaseAll();
            server.finishAndReleaseAll();
        }
    }
}
