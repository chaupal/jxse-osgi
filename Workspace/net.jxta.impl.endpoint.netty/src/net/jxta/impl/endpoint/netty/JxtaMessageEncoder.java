package net.jxta.impl.endpoint.netty;

import java.io.IOException;
import java.util.List;
import java.nio.ByteBuffer;
import io.netty.buffer.Unpooled;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.MessageToMessageEncoder;
import io.netty.channel.ChannelHandlerContext;
import net.jxta.endpoint.Message;
import net.jxta.endpoint.WireFormatMessage;
import net.jxta.endpoint.WireFormatMessageFactory;
import net.jxta.peergroup.PeerGroup;
import net.jxta.impl.endpoint.msgframing.MessagePackageHeader;

/**
 * Encodes a Message instance into the corresponding wire header and body, using the default
 * encoding for WireFormatMessageFactory.
 *
 * @author iain.mcginniss@onedrum.com
 */

public class JxtaMessageEncoder extends MessageToMessageEncoder<Message> {

    public static final String NAME = "jxtaMessageEncoder";
    private PeerGroup peerGroup;

    JxtaMessageEncoder(PeerGroup peerGroup) {
        this.peerGroup = peerGroup;
    }

	@Override
    protected void encode(ChannelHandlerContext ctx, Message message, List<Object> out) throws Exception {
        WireFormatMessage wire = WireFormatMessageFactory.toWireExternal(message, WireFormatMessageFactory.DEFAULT_WIRE_MIME, null, peerGroup);
        out.add(frame(wire.getByteBuffers()));
    }

    static ByteBuf frame(ByteBuffer[] body) throws IOException {
        long length = 0;
        for (ByteBuffer part : body) length += part.remaining();
        if (length > 64 * 1024 * 1024) throw new IOException("Oversized JXTA frame");
        MessagePackageHeader header = new MessagePackageHeader();
        header.setContentLengthHeader(length);
        header.setContentTypeHeader(WireFormatMessageFactory.DEFAULT_WIRE_MIME);
        return Unpooled.wrappedBuffer(Unpooled.wrappedBuffer(header.getByteBuffer()),
                Unpooled.wrappedBuffer(body));
    }
}
