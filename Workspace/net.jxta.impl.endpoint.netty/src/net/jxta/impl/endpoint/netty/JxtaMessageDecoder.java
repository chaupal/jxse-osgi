package net.jxta.impl.endpoint.netty;

import java.util.List;
import io.netty.handler.codec.MessageToMessageDecoder;
import io.netty.channel.ChannelHandlerContext;

import net.jxta.document.MimeMediaType;
import net.jxta.endpoint.WireFormatMessageFactory;
import net.jxta.peergroup.PeerGroup;

/**
 * Decodes JXTA message frames from their network form into logical Message objects,
 * and passes them upstream.
 *
 * @author iain.mcginniss@onedrum.com
 */

public class JxtaMessageDecoder extends MessageToMessageDecoder<SerializedMessage> {

    public static final String NAME = "jxtaMessageDecoder";
    private PeerGroup peerGroup;

    JxtaMessageDecoder(PeerGroup peerGroup) {
        this.peerGroup = peerGroup;
    }

	@Override
    protected void decode(ChannelHandlerContext ctx, SerializedMessage message, List<Object> out) throws Exception {
        MimeMediaType contentType = message.getMessageHeader().getContentTypeHeader();
        out.add(WireFormatMessageFactory.fromBufferExternal(message.getMessageContents(), contentType, null, peerGroup));
    }
}
