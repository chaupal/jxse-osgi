package net.jxta.impl.endpoint.netty;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	InetSocketAddressTranslatorTest.class,
	JxtaProtocolHandlerTest.class,
	MessageDispatchHandlerTest.class,
	NettyTransportClientTest.class,
	NettyTransportServerTest.class
})
public class TestSuiteNetty {

}
