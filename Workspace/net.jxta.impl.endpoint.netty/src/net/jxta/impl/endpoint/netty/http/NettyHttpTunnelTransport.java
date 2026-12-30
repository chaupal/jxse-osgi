package net.jxta.impl.endpoint.netty.http;

import net.jxta.impl.endpoint.netty.NettyTransport;

/**
 * Full-duplex WebSocket transport using HTTP/1.1 Upgrade.
 * The historical JXTA protocol label "http2" is retained for configuration.
 * Both peers must support the jxse.binary.v1 WebSocket subprotocol.
 *
 * @author iain.mcginniss@onedrum.com
 */
public class NettyHttpTunnelTransport extends NettyTransport {

    @Override
    protected boolean useWebSocket() { return true; }

    @Override
    protected String getDefaultProtocolName() {
        return "http2";
    }

    @Override
    protected int getDefaultPort() {
        return 8080;
    }

    @Override
    protected int getDefaultPortRangeLowerBound() {
    	return 8081;
    }

    @Override
    protected int getDefaultPortRangeUpperBound() {
    	return 8099;
    }

    @Override
    protected String getTransportDescriptiveName() {
        return "HTTP Tunnel";
    }

}
