package net.jxta.socket;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	SocketServerTest.class,
	SocketClientTest.class
})
public class TestSuiteSocket {

}