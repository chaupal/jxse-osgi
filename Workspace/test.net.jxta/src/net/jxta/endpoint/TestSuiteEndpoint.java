package net.jxta.endpoint;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	ByteArrayMessageElementTest.class,
	EndpointAddressTest.class,
	InputStreamMessageElementTest.class,
	MessageTest.class,
	MessengerStateBarrierTest.class,
	MessengerStateListenerListTest.class,
	//SerializationPerformanceTest.class,
	StringMessageElementTest.class
})
public class TestSuiteEndpoint {

}
