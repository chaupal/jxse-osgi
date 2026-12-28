package net.jxta.core.socket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.Set;

import net.jxta.credential.Credential;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.peer.PeerID;
import net.jxta.peergroup.PeerGroup;
import net.jxta.pipe.OutputPipeEvent;
import net.jxta.pipe.PipeMsgEvent;
import net.jxta.protocol.PipeAdvertisement;

public interface IJxtaSocket {

	/**
	* The name of the cipher algorithm.
	*/
	String ASYMMETRIC_ALGORITHM = "RSA/ECB/OAEPPadding";
	String SYMMETRIC_ALGORITHM = "DESede";

	/**
	 * The netPeerGroup needs to be set when resolving SocketAddresses with only the peerID supplied.
	 * @param netPeerGroup
	 */
	void setNetPeerGroup(PeerGroup netPeerGroup);

	/**
	 * {@inheritDoc}
	 * <p/>
	 * Unsupported operation, an IOException will be thrown.
	 *
	 * @throws IOException Thrown in all cases as this operation is not supported.
	 */
	void bind(SocketAddress address) throws IOException;

	/**
	 * {@inheritDoc}
	 * <p/>
	 * The default connect timeout of 60 seconds is used If SocketAddress is not an instance of JxtaSocketAddress, an
	 * IOException will be thrown.
	 */
	void connect(SocketAddress address) throws IOException;

	/**
	 * {@inheritDoc}
	 * <p/>
	 * If SocketAddress is not an instance of JxtaSocketAddress, an IOException will be thrown.
	 */
	void connect(SocketAddress address, int timeout) throws IOException;

	/**
	 * Connects to a JxtaServerSocket on any peer within the default timeout of 60 seconds
	 *
	 * @param group   group context
	 * @param pipeAdv PipeAdvertisement
	 * @throws IOException if an io error occurs
	 */
	void connect(PeerGroup group, PipeAdvertisement pipeAdv) throws IOException;

	/**
	 * Connects to a JxtaServerSocket on any peer within a timeout specified in milliseconds
	 *
	 * @param group   group context
	 * @param pipeAdv PipeAdvertisement
	 * @param timeout in milliseconds
	 * @throws IOException if an io error occurs
	 */
	void connect(PeerGroup group, PipeAdvertisement pipeAdv, int timeout) throws IOException;

	/**
	 * Connects to a JxtaServerSocket on a specific peer within a timeout specified in milliseconds
	 *
	 * @param group   group context
	 * @param peerid  peer to connect to
	 * @param pipeAdv PipeAdvertisement
	 * @param timeout timeout in milliseconds
	 * @throws IOException if an io error occurs
	 */
	void connect(PeerGroup group, PeerID peerid, PipeAdvertisement pipeAdv, int timeout) throws IOException;

	/**
	 * Sets our credential to be used by this socket connection. If no
	 * credentials are set, the default group credential will be used.
	 *
	 * @param localCredential The credential to be used for connection responses
	 *                     or <tt>null</tt> if the default credential is to be used.
	 */
	void setCredential(Credential localCredential);

	/**
	 * {@inheritDoc}
	 */
	boolean isBound();

	/**
	 * {@inheritDoc}
	 */
	boolean isConnected();

	/**
	 * {@inheritDoc}
	 */
	InputStream getInputStream() throws IOException;

	/**
	 * {@inheritDoc}
	 */
	OutputStream getOutputStream() throws IOException;

	/**
	 * {@inheritDoc}
	 * <p/>
	 * We hard-close both the input and output streams. Nothing can be
	 * written or read to the socket after this method. Any queued incoming
	 * data is discarded. Any additional incoming messages will be ACKed but
	 * their content will be discarded. We will attempt to send any data which
	 * has already been written to the OutputStream.
	 * <p/>
	 * Once the output queue is empty we will send a close message to tell
	 * the remote side that no more data is coming.
	 * <p/>
	 * This is the only method in this class which is {@code synchronized}.
	 * All others use internal synchronization.
	 */
	void close() throws IOException;

	/**
	 * {@inheritDoc}
	 */
	void pipeMsgEvent(PipeMsgEvent event);

	/**
	 * {@inheritDoc}
	 */
	void outputPipeEvent(OutputPipeEvent event);

	/**
	 * {@inheritDoc}
	 */
	int getSoTimeout() throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	void setSoTimeout(int soTimeout) throws SocketException;

	/**
	 * Gets the Retry Timeout of the reliability layer
	 *
	 * @return The retry Timeout value
	 */
	int getRetryTimeout();

	/**
	 * Sets the Retry Timeout of the underlying reliability layer.
	 * In reliable mode it is possible for this call to block
	 * trying to obtain a lock on reliable input stream
	 *
	 * @param retryTimeout The new retry timeout value
	 * @throws SocketException if an I/O error occurs
	 */
	void setRetryTimeout(int retryTimeout) throws SocketException;

	/**
	 * When in reliable mode, gets the Reliable library window size
	 *
	 * @return The windowSize value
	 */
	int getWindowSize();

	/**
	 * When in reliable mode, sets the Reliable library window size
	 *
	 * @param windowSize The new window size value
	 * @throws SocketException if an I/O error occurs
	 */
	void setWindowSize(int windowSize) throws SocketException;

	/**
	 * Returns the closed state of the JxtaSocket.
	 *
	 * @return true if the socket has been closed
	 */
	boolean isClosed();

	/**
	 * {@inheritDoc}
	 */
	int getSendBufferSize() throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	void setSendBufferSize(int size) throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	int getReceiveBufferSize() throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	boolean getKeepAlive() throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	int getTrafficClass() throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	void setTrafficClass(int tc) throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	boolean isInputShutdown();

	/**
	 * {@inheritDoc}
	 */
	boolean isOutputShutdown();

	/**
	 * {@inheritDoc}
	 */
	void sendUrgentData(int data) throws IOException;

	/**
	 * {@inheritDoc}
	 */
	void setOOBInline(boolean state) throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	void setKeepAlive(boolean state) throws SocketException;

	/**
	 * {@inheritDoc}
	 */
	void shutdownInput() throws IOException;

	/**
	 * {@inheritDoc}
	 */
	void shutdownOutput() throws IOException;

	/**
	 * {@inheritDoc}
	 */
	SocketAddress getLocalSocketAddress();

	/**
	 * {@inheritDoc}
	 */
	SocketAddress getRemoteSocketAddress();

	/**
	 * {@inheritDoc}
	 * <p/>
	 * This output is suitable for debugging but should not be parsed. All
	 * of the information is available through other means.
	 */
	String toString();

	/**
	 * Returns the verified connect message EndpointAddress set
	 * @return The verified connect message EndpointAddress set
	 */
	Set<EndpointAddress> getVerifiedAddressSet();
}
