package net.jxta.impl.endpoint;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	AsynchronousMessengerTest.class,
	EndpointApiTest.class,
	XportConfTest.class
})
public class TestSuiteImplEndpoint {

}
