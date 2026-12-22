package net.jxta.impl.cm;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	CmRandomLoadTester.class,
	CmXIndiceImplTest.class,
	IndexRandomLoadTester.class,
	InMemorySrdiConcurrencyTest.class,
	InMemorySrdiLoadTest.class,
	InMemorySrdiTest.class,
	SrdiManagerPeriodicPushTaskTest.class,
	SrdiReplicaTest.class,
	SrdiTest.class,
	XIndiceCmConcurrencyTest.class,
	XIndiceSrdiConcurrencyTest.class,
	XIndiceSrdiIndexBackendOldLoadTest.class,
	XIndiceCmTest.class,
	XIndiceSrdiLoadTest.class,
	XIndiceSrdiTest.class
})
public class TestSuiteCM {

}
