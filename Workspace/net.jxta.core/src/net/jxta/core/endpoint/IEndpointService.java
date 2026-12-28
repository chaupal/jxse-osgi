package net.jxta.core.endpoint;

import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.EndpointListener;
import net.jxta.endpoint.EndpointService;
import net.jxta.endpoint.Message;
import net.jxta.endpoint.MessageFilterListener;
import net.jxta.endpoint.MessageTransport;
import net.jxta.endpoint.Messenger;
import net.jxta.endpoint.MessengerEvent;
import net.jxta.endpoint.MessengerEventListener;

import java.util.Collection;
import java.util.Iterator;

import net.jxta.document.Advertisement;
import net.jxta.document.MimeMediaType;
import net.jxta.endpoint.router.EndpointRoutingTransport;
import net.jxta.exception.PeerGroupException;
import net.jxta.id.ID;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;
import net.jxta.protocol.ModuleImplAdvertisement;

public interface IEndpointService {

	String VERIFIED_ADDRESS_SET = "VERIFIED_ADDRESS_SET";
	String MESSAGE_SIGNER_SET = "MESSAGE_SIGNER_SET";
	String MESSAGE_LOOPBACK = "MESSAGE_LOOPBACK";
	/**
	 * The Wire Message Format we will use by default.
	 */
	MimeMediaType DEFAULT_MESSAGE_TYPE = new MimeMediaType("application/x-jxta-msg").intern();
	/**
	 * The name of this service.
	 */
	String ENDPOINTSERVICE_NAME = "EndpointService";
	/**
	 * The Message empty namespace. This namespace is reserved for use by
	 * applications. It will not be used by core protocols.
	 */
	String MESSAGE_EMPTY_NS = "";
	/**
	 * The Message "jxta" namespace. This namespace is reserved for use by
	 * core protocols. It will not be used by applications.
	 */
	String MESSAGE_JXTA_NS = "jxta";
	/**
	 * Namespace in which the message source address will be placed.
	 */
	String MESSAGE_SOURCE_NS = MESSAGE_JXTA_NS;
	/**
	 * Element name in which the message source address will be placed.
	 */
	String MESSAGE_SOURCE_NAME = "EndpointSourceAddress";
	/**
	 * Namespace in which the message destination address will be placed.
	 */
	String MESSAGE_DESTINATION_NS = MESSAGE_JXTA_NS;
	/**
	 * Element name in which the message destination address will be placed.
	 * This element is used for loopback detection during propagate. Only
	 * propagate messages currently contain this element.
	 */
	String MESSAGE_DESTINATION_NAME = "EndpointDestinationAddress";
	/**
	 * Namespace in which the message source peer address will be placed.
	 */
	String MESSAGE_SRCPEERHDR_NS = MESSAGE_JXTA_NS;
	/**
	 * Element name in which the message source peer address will be placed.
	 * This element is used for loopback detection during propagate. Only
	 * propagated messages currently contain this element.
	 */
	String MESSAGE_SRCPEERHDR_NAME = "EndpointHeaderSrcPeer";

	/**
	 * {@inheritDoc}
	 */
	void init(PeerGroup group, ID assignedID, Advertisement impl) throws PeerGroupException;

	/**
	 * {@inheritDoc}
	 */
	int startApp(String[] args);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * The transports and services are going to be stopped as well. When
	 * they are, they will dereference us and we'll go into oblivion.
	 */
	void stopApp();

	/**
	 * {@inheritDoc}
	 */
	PeerGroup getGroup();

	/**
	 * {@inheritDoc}
	 */
	ModuleImplAdvertisement getImplAdvertisement();

	/**
	 * {@inheritDoc}
	 */
	void propagate(Message msg, String serviceName, String serviceParam);

	/**
	 * {@inheritDoc}
	 */
	void propagate(Message msg, String serviceName, String serviceParam, int initialTTL);

	/**
	 * {@inheritDoc}
	 */
	void processIncomingMessage(Message msg, EndpointAddress srcAddress, EndpointAddress dstAddress);

	/**
	 * {@inheritDoc}
	 */
	void processIncomingMessage(Message msg);

	/**
	 * {@inheritDoc}
	 */
	MessengerEventListener addMessageTransport(MessageTransport transpt);

	/**
	 * {@inheritDoc}
	 */
	boolean removeMessageTransport(MessageTransport transpt);

	/**
	 * {@inheritDoc}
	 */
	Iterator<MessageTransport> getAllMessageTransports();

	/**
	 * {@inheritDoc}
	 */
	MessageTransport getMessageTransport(String name);

	/**
	 * {@inheritDoc}
	 */
	boolean addMessengerEventListener(MessengerEventListener listener, int prio);

	/**
	 * {@inheritDoc}
	 */
	boolean removeMessengerEventListener(MessengerEventListener listener, int prio);

	/**
	 * {@inheritDoc}
	 */
	boolean addIncomingMessageListener(EndpointListener listener, String serviceName, String serviceParam);

	/**
	 * {@inheritDoc}
	 */
	EndpointListener getIncomingMessageListener(String serviceName, String serviceParam);

	/**
	 * {@inheritDoc}
	 */
	EndpointListener removeIncomingMessageListener(String serviceName, String serviceParam);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * Note: canonical messenger itself does not do any address rewriting.
	 * Any address rewriting must be specified when getting a channel. However,
	 * canonical knows the default group redirection for its owning endpoint and
	 * will automatically skip redirection if it is the same.
	 */

	Messenger getCanonicalMessenger(EndpointAddress addr, Object hint);

	/**
	 * {@inheritDoc}
	 */
	void addIncomingMessageFilterListener(MessageFilterListener listener, String namespace, String name);

	/**
	 * {@inheritDoc}
	 */
	void addOutgoingMessageFilterListener(MessageFilterListener listener, String namespace, String name);

	/**
	 * {@inheritDoc}
	 */
	MessageFilterListener removeIncomingMessageFilterListener(MessageFilterListener listener, String namespace,
			String name);

	/**
	 * {@inheritDoc}
	 */
	MessageFilterListener removeOutgoingMessageFilterListener(MessageFilterListener listener, String namespace,
			String name);

	/**
	 * {@inheritDoc}
	 *
	 * <p/>Redistribute the event to those interested.
	 */
	boolean messengerReady(MessengerEvent event);

	/**
	 * Provides the EndpointRouter attached to this EndpointService.
	 * 
	 * @return the endpoint router object.
	 */
	EndpointRoutingTransport getEndpointRouter();

	/**
	 * {@inheritDoc}
	 */
	boolean isReachable(PeerID pid, boolean tryToConnect);

	/**
	 * {@inheritDoc}
	 *
	 * @deprecated legacy method.
	 */
	@Deprecated
	boolean getMessenger(MessengerEventListener listener, EndpointAddress addr, Object hint);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * convenience method not supported here.
	 */
	Messenger getMessenger(EndpointAddress addr);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * convenience method not supported here.
	 */
	Messenger getMessengerImmediate(EndpointAddress addr, Object hint);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * convenience method not supported here.
	 */
	Messenger getMessenger(EndpointAddress addr, Object hint);

	/**
	 * {@inheritDoc }
	 */
	boolean isConnectedToRelayPeer();

	/**
	 * {@inheritDoc }
	 */
	Collection<PeerID> getConnectedRelayPeers();

}