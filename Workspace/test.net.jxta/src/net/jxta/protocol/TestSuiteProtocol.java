package net.jxta.protocol;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	DiscoveryQueryMsgTest.class,
	DiscoveryResponseMsgTest.class,
	GroupConfigTest.class,
	PeerAdvertisementTest.class,
	PipeAdvertisementTest.class,
	RdvAdvertisementTest.class,
	ResolverMsgTest.class,
	ResolverQueryMsgTest.class,
	ResolverResponseMsgTest.class,
	ResolverSrdiMsgTest.class,
	SignedAdvertisementTest.class,
	SrdiMessageTest.class
})
public class TestSuiteProtocol {

}
