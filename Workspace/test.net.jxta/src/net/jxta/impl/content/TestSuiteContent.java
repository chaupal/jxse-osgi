package net.jxta.impl.content;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	EventAggregatorTest.class,
	ModuleLifecycleManagerTest.class,
	ModuleLifecycleTrackerTest.class,
	ModuleWrapperFactoryTest.class,
	TransferAggregatorTest.class
})
public class TestSuiteContent {

}
