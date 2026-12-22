package net.jxta.impl.util.threads;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	SelfCancellingTaskTest.class,
	TaskManagerTest.class
})
public class TestSuiteThreads {

}
