package net.jxse.systemtests.colocated;

import static org.junit.jupiter.api.Assertions.*;


import java.io.IOException;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import net.jxta.document.AdvertisementFactory;
import net.jxta.endpoint.ByteArrayMessageElement;
import net.jxta.endpoint.Message;
import net.jxta.endpoint.StringMessageElement;
import net.jxta.id.IDFactory;
import net.jxta.impl.pipe.JxtaBiDiPipe;
import net.jxta.impl.pipe.JxtaServerPipe;
import net.jxta.impl.pipe.ServerPipeAcceptListener;
import net.jxta.peer.PeerID;
import net.jxta.pipe.PipeID;
import net.jxta.pipe.PipeMsgEvent;
import net.jxta.pipe.PipeMsgListener;
import net.jxta.pipe.PipeService;
import net.jxta.core.platform.INetworkManager;
import net.jxta.core.util.PipeStateListener;
import net.jxta.endpoint.router.RouteController;
import net.jxta.protocol.PipeAdvertisement;

public class SystemTestUtils {
    // Allow time for multicast discovery and pipe resolution on a cold framework.
    private static final int CONNECT_TIMEOUT_SECONDS = 30;

    private static final String TEST_NAMESPACE = "SystemTest";
    private static final String STRING_PAYLOAD_ELEMENT = "strPayload";
	private static final String EXTRA_BYTES_ELEMENT = "extraBytes";

    public static JxtaServerPipe createServerPipe(INetworkManager manager) throws IOException {
    	return createServerPipe(manager, null);
    }

    public static JxtaServerPipe createServerPipe(INetworkManager manager, ServerPipeAcceptListener listener) throws IOException {
        PipeID pipeId = IDFactory.newPipeID(manager.getNetPeerGroup().getPeerGroupID());
        PipeAdvertisement pipeAd = createUnicastPipeAd(pipeId);
        if(listener == null) {
            return new JxtaServerPipe(manager.getNetPeerGroup(), pipeAd);
        } else {
            return new JxtaServerPipe(manager.getNetPeerGroup(), pipeAd, listener);
        }
    }

    public static PipeAdvertisement createUnicastPipeAd(PipeID pipeID) {
        PipeAdvertisement advertisement = (PipeAdvertisement)
        AdvertisementFactory.newAdvertisement(PipeAdvertisement.getAdvertisementType());

        advertisement.setPipeID(pipeID);
        advertisement.setType(PipeService.UnicastType);

        return advertisement;
    }

    public static Message createMessage(String payload, int numExtraBytes) {
    	Message msg = new Message();
        msg.addMessageElement(TEST_NAMESPACE, new StringMessageElement(STRING_PAYLOAD_ELEMENT, payload, null));
        
        if(numExtraBytes > 0) {
        	ByteArrayMessageElement extra = new ByteArrayMessageElement(EXTRA_BYTES_ELEMENT, null, createRandomBytes(numExtraBytes), null);
        	msg.addMessageElement(TEST_NAMESPACE, extra);
        }
        
        return msg;
    }
    
    private static byte[] createRandomBytes(int numExtraBytes) {
    	Random r = new Random();
		byte[] extraBytes = new byte[numExtraBytes];
		r.nextBytes(extraBytes);
		
		return extraBytes;
	}

	public static Message createMessage(String payload) {
        return createMessage(payload, 0);
    }
	
	public static String getMessageString(Message msg) {
		return msg.getMessageElement(TEST_NAMESPACE, STRING_PAYLOAD_ELEMENT).toString();
	}

    public static void testPeerCommunication(INetworkManager aliceManager, INetworkManager bobManager) throws IOException, InterruptedException {
        exchangeRequest(aliceManager, bobManager, createMessage("hello alice"));
    }

    static Message exchangeRequest(INetworkManager aliceManager, INetworkManager bobManager,
            Message request) throws IOException, InterruptedException {
        AtomicReference<Message> received = new AtomicReference<>();
        if (aliceManager.getMode() == INetworkManager.ConfigMode.ADHOC) {
            // These colocated peers know one another. Exchange the actual routes
            // before opening a pipe so the first reply has a return path.
            RouteController aliceRouter = aliceManager.getNetPeerGroup().getEndpointService().getEndpointRouter().getRouteController();
            RouteController bobRouter = bobManager.getNetPeerGroup().getEndpointService().getEndpointRouter().getRouteController();
            aliceRouter.addRoute(bobRouter.getLocalPeerRoute());
            bobRouter.addRoute(aliceRouter.getLocalPeerRoute());
        }
    	final CountDownLatch pipeEstablished = new CountDownLatch(1);
        final CountDownLatch aliceRequestReceived = new CountDownLatch(1);
        final CountDownLatch bobResponseReceived = new CountDownLatch(1);

        final AtomicReference<JxtaBiDiPipe> aliceAcceptedPipe = new AtomicReference<JxtaBiDiPipe>();

        ServerPipeAcceptListener listener = new ServerPipeAcceptListener() {
            public void pipeAccepted(JxtaBiDiPipe pipe) {
                aliceAcceptedPipe.set(pipe);
                pipeEstablished.countDown();
            }

            public void serverPipeClosed() {}
        };

        JxtaServerPipe aliceServerPipe = createServerPipe(aliceManager, listener);

        PipeMsgListener aliceListener = new PipeMsgListener() {
            public void pipeMsgEvent(PipeMsgEvent event) {
                received.compareAndSet(null, event.getMessage());
                aliceRequestReceived.countDown();
            }
        };

        PipeMsgListener bobListener = new PipeMsgListener() {
            public void pipeMsgEvent(PipeMsgEvent event) {
                bobResponseReceived.countDown();
            }
        };
        //TODO We have an issue on initialisation which means need to wait for services to be running before executing test. Only effects relay tests.
        Thread.sleep(5000);
        // Resolve the known ad hoc peer directly instead of relying on LAN multicast.
        PeerID target = aliceManager.getMode() == INetworkManager.ConfigMode.ADHOC
                ? aliceManager.getNetPeerGroup().getPeerID() : null;
        JxtaBiDiPipe bobPipe = connectNonBlocking(bobManager, target, aliceServerPipe.getPipeAdv(), bobListener);

        assertTrue(pipeEstablished.await(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS), "Failed to establish pipe");
        aliceAcceptedPipe.get().setMessageListener(aliceListener);

        // The server can accept before the client finishes its half of the handshake.
        CountDownLatch clientReady = new CountDownLatch(1);
        bobPipe.setPipeStateListener((source, event) -> {
            if (event == PipeStateListener.PIPE_OPENED_EVENT) clientReady.countDown();
        });
        if (!bobPipe.isBound()) {
            assertTrue(clientReady.await(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS), "Client pipe did not open");
        }
        assertTrue(bobPipe.sendMessage(request), "Client rejected request");
        assertTrue(aliceRequestReceived.await(5, TimeUnit.SECONDS), "Failed to send message from bob to alice");

        aliceAcceptedPipe.get().sendMessage(SystemTestUtils.createMessage("hello bob"));
        assertTrue(bobResponseReceived.await(5, TimeUnit.SECONDS), "Failed to send messages from alice to bob");
        return received.get();
    }

    private static JxtaBiDiPipe connectNonBlocking(INetworkManager clientManager, PeerID target,
												 PipeAdvertisement pipeAdv,
												 PipeMsgListener clientListener) throws IOException
    {
        final JxtaBiDiPipe biDiPipe = new JxtaBiDiPipe();
        biDiPipe.setWindowSize(20);
        biDiPipe.connect(clientManager.getNetPeerGroup(), target, pipeAdv, CONNECT_TIMEOUT_SECONDS * 1000, clientListener, true);
        return biDiPipe;
    }

	public static PipeEnds createBiDiPipe(INetworkManager acceptor, INetworkManager requestor, final PipeMsgListener acceptorListener, final PipeMsgListener requestorListener, long timeout, TimeUnit timeoutUnit) throws IOException, InterruptedException {
		final CountDownLatch acceptLatch = new CountDownLatch(1);
		final AtomicReference<JxtaBiDiPipe> acceptedPipeRef = new AtomicReference<JxtaBiDiPipe>();
		JxtaServerPipe serverPipe = createServerPipe(acceptor, new ServerPipeAcceptListener() {
			public void serverPipeClosed() {}
			
			public void pipeAccepted(JxtaBiDiPipe pipe) {
				pipe.setMessageListener(acceptorListener);
				acceptedPipeRef.set(pipe);
				acceptLatch.countDown();
			}
		});
		
		Thread.sleep(5000);
		
		JxtaBiDiPipe clientPipeEnd = connectNonBlocking(requestor, null, serverPipe.getPipeAdv(), requestorListener);
		boolean success = acceptLatch.await(timeout, timeoutUnit);
		serverPipe.close();
		
		if(success) {
			return new PipeEnds(acceptedPipeRef.get(), clientPipeEnd);
		} else {
			fail("Failed to establish connection between peers");
			return null;
		}
	}

	public static void checkMessagesEqual(Message sentMessage, Message receivedMessage) {
		assertTrue(receivedMessage.getMessageElement(TEST_NAMESPACE, STRING_PAYLOAD_ELEMENT) != null);
		
		String sentString = sentMessage.getMessageElement(TEST_NAMESPACE, STRING_PAYLOAD_ELEMENT).toString();
		String receivedString = receivedMessage.getMessageElement(TEST_NAMESPACE, STRING_PAYLOAD_ELEMENT).toString();
		
		assertEquals(sentString, receivedString);
		
		if(sentMessage.getMessageElement(TEST_NAMESPACE, EXTRA_BYTES_ELEMENT) != null) {
			assertTrue(receivedMessage.getMessageElement(TEST_NAMESPACE, EXTRA_BYTES_ELEMENT) != null);
			
			byte[] sentBytes = ((ByteArrayMessageElement)sentMessage.getMessageElement(TEST_NAMESPACE, EXTRA_BYTES_ELEMENT)).getBytes();
			byte[] receivedBytes=  ((ByteArrayMessageElement)receivedMessage.getMessageElement(TEST_NAMESPACE, EXTRA_BYTES_ELEMENT)).getBytes();
			
			assertArrayEquals(sentBytes, receivedBytes);
		}
	}
}
