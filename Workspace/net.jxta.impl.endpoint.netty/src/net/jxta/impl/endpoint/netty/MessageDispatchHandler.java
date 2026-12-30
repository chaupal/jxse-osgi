package net.jxta.impl.endpoint.netty;

import io.netty.channel.*;
import java.io.IOException;
import java.net.ConnectException;
import java.nio.channels.ClosedChannelException;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.jxta.endpoint.EndpointAddress;
import net.jxta.endpoint.Message;
import net.jxta.impl.endpoint.msgframing.WelcomeMessage;
import net.jxta.core.logging.Logging;

/**
 * The terminal upstream listener, which takes decoded messages (either WelcomeMessage or Message)
 * and passes this information up to the MessageArrivalListener - typically, the NettyMessenger
 * for this connection.
 *
 * @author iain.mcginniss@onedrum.com
 */
public class MessageDispatchHandler extends ChannelInboundHandlerAdapter {

    private static final Logger LOG = Logger.getLogger(MessageDispatchHandler.class.getName());

    public static final String NAME = "messageDispatch";

    private final NettyChannelRegistry registry;
    private final ReentrantLock listenerLock;
    // guarded by listenerLock
    private volatile MessageArrivalListener listener;
    // guarded by listenerLock
    private final Queue<Runnable> events;

    public MessageDispatchHandler(NettyChannelRegistry registry) {
        this.registry = registry;
        listenerLock = new ReentrantLock();
        events = new LinkedList<Runnable>();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        dispatchImportantListenerEvent(new Runnable() {
            public void run() {
                listener.connectionDied();
            }
        });
    }

    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        final MessageArrivalListener l = listener;
        if (l != null)
        {
            l.connectionDisposed();
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object incoming) throws Exception {
        if(incoming instanceof WelcomeMessage) {
            WelcomeMessage message = (WelcomeMessage) incoming;
            EndpointAddress logicalDestinationAddr = new EndpointAddress("jxta", message.getPeerID().getUniqueValue().toString(), null, null);
            registry.newConnection(ctx.channel(), message.getDestinationAddress(), logicalDestinationAddr);
            return;
        }

        final Message message = (Message) incoming;

        dispatchImportantListenerEvent(new Runnable() {
            public void run() {
                listener.messageArrived(message);
            }
        });
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        if(cause instanceof ConnectException) {
            LOG.log(Level.FINE, "Unable to connect to remote host");
        } else if(cause instanceof ClosedChannelException) {
            LOG.log(Level.FINE, "Channel to {0} has been closed", new Object[] { ctx.channel().remoteAddress() });
        } else if(cause instanceof IOException) {
            LOG.log(Level.FINE, "Channel to {0} has failed - {1}", new Object[] { ctx.channel().remoteAddress(), cause.getMessage() });
        } else if(Logging.SHOW_WARNING && LOG.isLoggable(Level.WARNING)) {
            LOG.log(Level.WARNING, "Unhandled exception in netty channel pipeline - closing connection", cause);
        }

        ctx.close();
    }

    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) {
        dispatchListenerEvent(() -> listener.channelSaturated(!ctx.channel().isWritable()));
    }

    public synchronized void setMessageArrivalListener(MessageArrivalListener listener) {
        listenerLock.lock();
        try {
            this.listener = listener;

            Runnable eventDispatcher;
            while((eventDispatcher = events.poll()) != null) {
                eventDispatcher.run();
            }
        } finally {
            listenerLock.unlock();
        }
    }

    /**
     * Runs the provided runnable if the listener has been set, otherwise
     * queues the runnable until the listener has been set. Use this for
     * critical events that the listener must know about.
     */
    private void dispatchImportantListenerEvent(Runnable r) {
        listenerLock.lock();
        try {
            if(listener == null) {
                events.add(r);
            } else {
                r.run();
            }
        } finally {
            listenerLock.unlock();
        }
    }

    /**
     * Runs the provided runnable if the listener has been set. Use this
     * instead of {@link #dispatchImportantListenerEvent(Runnable)} if the
     * event is a transient hint rather than critical information.
     */
    private void dispatchListenerEvent(Runnable r) {
        listenerLock.lock();
        try {
            if(listener != null) {
                r.run();
            }
        } finally {
            listenerLock.unlock();
        }
    }
}
