package net.jxta.impl.endpoint.netty;

import static org.junit.jupiter.api.Assertions.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.net.URI;
import java.nio.ByteBuffer;
import java.util.concurrent.TimeUnit;
import net.jxta.document.MimeMediaType;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.impl.endpoint.msgframing.MessagePackageHeader;
import net.jxta.impl.endpoint.msgframing.WelcomeMessage;
import net.jxta.peer.PeerID;
import org.junit.jupiter.api.*;

public class JxtaProtocolHandlerTest {
    private static final String TEST_PROTO_NAME = "tcp";
    private static final EndpointAddress LOCAL_ENDPOINT_ADDR = new EndpointAddress(TEST_PROTO_NAME, "10.1.1.1:12345", null, null);
    private static final EndpointAddress REMOTE_ENDPOINT_ADDR = new EndpointAddress(TEST_PROTO_NAME, "remoteaddr:54321", null, null);
    private static final PeerID LOCAL_PEER_ID = PeerID.create(URI.create("urn:jxta:uuid-59616261646162614E5047205032503304F8E1DEBB4942C0BF16DD923DEC949803"));
    private static final PeerID REMOTE_PEER_ID = PeerID.create(URI.create("urn:jxta:uuid-59616261646162614E50472050325033E7E1335996F44E38BD66B16349BB1F1E03"));
    private EmbeddedChannel channel;
    private ByteBuf hello;

    @BeforeEach void setUp() throws Exception {
        channel = new EmbeddedChannel(new JxtaProtocolHandler(new InetSocketAddressTranslator("tcp"),
                LOCAL_PEER_ID, REMOTE_ENDPOINT_ADDR, LOCAL_ENDPOINT_ADDR));
        hello = Unpooled.wrappedBuffer(new WelcomeMessage(LOCAL_ENDPOINT_ADDR, REMOTE_ENDPOINT_ADDR,
                REMOTE_PEER_ID, false).getByteBuffer());
    }

    @AfterEach void clean() {
        hello.release();
        channel.finishAndReleaseAll();
    }

    private void connect() {
        channel.writeInbound(hello.retainedDuplicate());
        assertEquals(REMOTE_PEER_ID, ((WelcomeMessage) channel.readInbound()).getPeerID());
    }

    private ByteBuf frame(byte... body) {
        MessagePackageHeader header = new MessagePackageHeader();
        header.setContentTypeHeader(MimeMediaType.AOS);
        header.setContentLengthHeader(body.length);
        return Unpooled.buffer().writeBytes(header.getByteBuffer()).writeBytes(body);
    }

    private void check(byte... expected) {
        SerializedMessage received = channel.readInbound();
        assertEquals(expected.length, received.getMessageHeader().getContentLengthHeader());
        assertEquals(ByteBuffer.wrap(expected), received.getMessageContents());
    }

    @Test void testSendsWelcomeMessageImmediately() throws Exception {
        ByteBuf data = channel.readOutbound();
        try {
            WelcomeMessage message = new WelcomeMessage();
            assertTrue(message.read(data.nioBuffer()));
            assertEquals(LOCAL_PEER_ID, message.getPeerID());
            assertEquals(REMOTE_ENDPOINT_ADDR, message.getDestinationAddress());
        } finally { data.release(); }
    }

    @Test void testConnectedBeforeReceivingWelcomeMessage() {
        assertTrue(channel.isActive());
        assertNull(channel.readInbound());
    }

    @Test void testReceiveWelcomeMessageInChunks() {
        while (hello.readableBytes() > 1) assertFalse(channel.writeInbound(hello.readRetainedSlice(1)));
        assertTrue(channel.writeInbound(hello.readRetainedSlice(1)));
        assertEquals(REMOTE_PEER_ID, ((WelcomeMessage) channel.readInbound()).getPeerID());
    }

    @Test void testWelcomeMessageTimeout() {
        channel.advanceTimeBy(6, TimeUnit.SECONDS);
        channel.runScheduledPendingTasks();
        assertFalse(channel.isActive());
    }

    @Test void testTimerRemovedAfterWelcomeReceived() {
        connect();
        channel.advanceTimeBy(6, TimeUnit.SECONDS);
        channel.runScheduledPendingTasks();
        assertTrue(channel.isActive());
    }

    @Test void testSendMessageWrapsWithFrame() throws Exception {
        connect();
        channel.writeInbound(JxtaMessageEncoder.frame(new ByteBuffer[] {
            ByteBuffer.wrap(new byte[] {1}), ByteBuffer.wrap(new byte[] {2})
        }));
        check((byte) 1, (byte) 2);
    }

    @Test void testReceiveEmptyFramedMessage() {
        connect();
        channel.writeInbound(frame());
        check();
    }

    @Test void testReceiveFramedMessage() {
        connect();
        channel.writeInbound(frame((byte) 42));
        check((byte) 42);
    }

    @Test void testReceiveFramedMessageInChunks() {
        connect();
        ByteBuf data = frame((byte) 11, (byte) 12);
        try {
            while (data.isReadable()) channel.writeInbound(data.readRetainedSlice(1));
            check((byte) 11, (byte) 12);
        } finally { data.release(); }
    }

    @Test void receiveWelcomeAndMessagesInOverlappingChunks() {
        ByteBuf data = Unpooled.wrappedBuffer(hello.retainedDuplicate(), frame((byte) 1), frame((byte) 2));
        channel.writeInbound(data.readRetainedSlice(hello.readableBytes() + 2));
        assertTrue(channel.readInbound() instanceof WelcomeMessage);
        channel.writeInbound(data);
        check((byte) 1);
        check((byte) 2);
    }

    @Test void receiveWelcomeAndMessagesInSingleChunk() {
        channel.writeInbound(Unpooled.wrappedBuffer(hello.retainedDuplicate(), frame(), frame((byte) 3)));
        assertTrue(channel.readInbound() instanceof WelcomeMessage);
        check();
        check((byte) 3);
    }

    @Test void testSendIllegallyLargeWelcomeMessage() {
        channel.pipeline().addLast(new MessageDispatchHandler((ch, dest, peer) -> fail()));
        channel.writeInbound(Unpooled.buffer().writeZero(4097));
        assertFalse(channel.isActive());
    }

    @Test void testSendInvalidWelcomeMessage() {
        channel.pipeline().addLast(new MessageDispatchHandler((ch, dest, peer) -> fail()));
        channel.writeInbound(Unpooled.wrappedBuffer("invalid\r\n".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        assertFalse(channel.isActive());
    }
}
