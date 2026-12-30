package net.jxta.impl.endpoint.netty;

import org.junit.jupiter.api.*;


import java.net.URI;

import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.Message;
import net.jxta.impl.endpoint.msgframing.WelcomeMessage;
import net.jxta.peer.PeerID;
import net.jxta.test.util.JUnitRuleMockery;

import org.jmock.Expectations;
import org.jmock.Sequence;

public class MessageDispatchHandlerTest {

    private static final PeerID PEER_ID = PeerID.create(URI.create("urn:jxta:uuid-59616261646162614E5047205032503314AAA35D8BB7416D923D8CD14576AE3F03"));

    @org.junit.jupiter.api.extension.RegisterExtension
    public JUnitRuleMockery mockContext = new JUnitRuleMockery();

    private MessageArrivalListener listener;
    private MessageDispatchHandler handler;
    private NettyChannelRegistry registry;
    private io.netty.channel.embedded.EmbeddedChannel channel;


    @BeforeEach
    public void setUp() throws Exception {
        registry = mockContext.mock(NettyChannelRegistry.class);
        listener = mockContext.mock(MessageArrivalListener.class);
        handler = new MessageDispatchHandler(registry);

        channel = new io.netty.channel.embedded.EmbeddedChannel(handler);
    }

    @Test
    public void testSendsMessageToListener() {
        final Message expectedMessage = new Message();
        mockContext.checking(new Expectations() {{
            oneOf(listener).messageArrived(expectedMessage);
        }});

        handler.setMessageArrivalListener(listener);

        channel.writeInbound(expectedMessage);
    }

    @Test
    public void testMessagesAreQueuedUntilListenerAttached() {
        final Sequence seq = mockContext.sequence("messages");
        final Message expectedMessage1 = new Message();
        final Message expectedMessage2 = new Message();
        final Message expectedMessage3 = new Message();

        channel.writeInbound(expectedMessage1);
        channel.writeInbound(expectedMessage2);
        channel.writeInbound(expectedMessage3);

        mockContext.checking(new Expectations() {{
            oneOf(listener).messageArrived(expectedMessage1); inSequence(seq);
            oneOf(listener).messageArrived(expectedMessage2); inSequence(seq);
            oneOf(listener).messageArrived(expectedMessage3); inSequence(seq);
        }});

        handler.setMessageArrivalListener(listener);
    }

    @Test
    public void testWelcomeMessageTriggersNewChannelCall() {
        handler.setMessageArrivalListener(listener);

        final EndpointAddress expectedLogicalAddress = new EndpointAddress("jxta", PEER_ID.getUniqueValue().toString(), null, null);
        final EndpointAddress directedAtAddress = new EndpointAddress("test://192.168.1.1:12345/blah");
        final WelcomeMessage message = new WelcomeMessage(directedAtAddress, new EndpointAddress("test://192.168.1.2:54321"), PEER_ID, true);

        mockContext.checking(new Expectations() {{
            oneOf(registry).newConnection(with(same(channel)), with(equal(directedAtAddress)), with(equal(expectedLogicalAddress)));
        }});

        channel.writeInbound(message);
    }

    @Test
    public void testWelcomeAndMessagesInQueue() {
        final Message message1 = new Message();
        final Message message2 = new Message();

        channel.writeInbound(message1);
        channel.writeInbound(message2);

        final Sequence seq = mockContext.sequence("arrivals");
        mockContext.checking(new Expectations() {{
            oneOf(listener).messageArrived(message1); inSequence(seq);
            oneOf(listener).messageArrived(message2); inSequence(seq);
        }});

        handler.setMessageArrivalListener(listener);
    }
}
