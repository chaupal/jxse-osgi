package net.jxta.logging;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	LoggingTest.class,
	JavaUtilLoggingLoggerTest.class
})
public class TestSuiteLogging {

}
