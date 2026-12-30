package net.jxta.impl.endpoint.netty;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.impl.endpoint.msgframing.MessagePackageHeader;
import net.jxta.impl.endpoint.msgframing.WelcomeMessage;
import net.jxta.peer.PeerID;

/** One decoder per connection. Netty owns the cumulation across partial reads. */
public final class JxtaProtocolHandler extends ByteToMessageDecoder {
    static final int MAX_WELCOME_MESSAGE_SIZE = 4096;
    private final AddressTranslator addrTranslator;
    private final PeerID localPeerId;
    private final EndpointAddress connectToAddress;
    private final EndpointAddress returnAddress;
    private ScheduledFuture<?> deadline;
    private MessagePackageHeader header;
    private boolean welcomed;

    JxtaProtocolHandler(AddressTranslator translator, PeerID peer, EndpointAddress destination, EndpointAddress source) {
        addrTranslator = translator;
        localPeerId = peer;
        connectToAddress = destination;
        returnAddress = source;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        WelcomeMessage welcome = new WelcomeMessage(getDestinationAddress(ctx), getSourceAddress(ctx), localPeerId, false);
        deadline = ctx.executor().schedule(() -> { ctx.close(); }, 5, TimeUnit.SECONDS);
        ctx.writeAndFlush(Unpooled.wrappedBuffer(welcome.getByteBuffer())).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
        ctx.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        if (deadline != null) deadline.cancel(false);
        super.channelInactive(ctx);
    }

    private EndpointAddress getDestinationAddress(ChannelHandlerContext ctx) {
        if(connectToAddress != null) {
            return connectToAddress;
        }

        return addrTranslator.toEndpointAddress(ctx.channel().remoteAddress());
    }

    private EndpointAddress getSourceAddress(ChannelHandlerContext ctx) {
        EndpointAddress srcAddr;
        if(returnAddress != null) {
            srcAddr = returnAddress;
        } else if(ctx.channel().parent() != null) {
            srcAddr = addrTranslator.toEndpointAddress(ctx.channel().localAddress(), ctx.channel().parent().localAddress());
        } else {
            srcAddr = addrTranslator.toEndpointAddress(ctx.channel().localAddress());
        }
        return srcAddr;
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf input, List<Object> out) throws IOException {
        if (!welcomed) {
            ByteBuffer view = input.nioBuffer().slice();
            WelcomeMessage hello = new WelcomeMessage();
            if (!hello.read(view)) {
                if (input.readableBytes() > MAX_WELCOME_MESSAGE_SIZE) throw new IOException("Oversized welcome");
                return;
            }
            if (view.position() > MAX_WELCOME_MESSAGE_SIZE) throw new IOException("Oversized welcome");
            input.skipBytes(view.position());
            welcomed = true;
            deadline.cancel(false);
            out.add(hello);
            return;
        }
        if (header == null) {
            ByteBuffer view = input.nioBuffer().slice();
            MessagePackageHeader parsed = new MessagePackageHeader();
            boolean complete = parsed.readHeader(view);
            if ((complete ? view.position() : input.readableBytes()) > 128 * 1024) throw new IOException("Oversized header");
            if (!complete) return;
            long size = parsed.getContentLengthHeader();
            if (size < 0 || size > 64 * 1024 * 1024) throw new IOException("Invalid JXTA frame size " + size);
            input.skipBytes(view.position());
            header = parsed;
        }
        int size = (int) header.getContentLengthHeader();
        if (input.readableBytes() < size) return;
        byte[] body = new byte[size];
        input.readBytes(body);
        out.add(new SerializedMessage(header, ByteBuffer.wrap(body)));
        header = null;
    }
}
