package net.jxta.util;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	CountingOutputStreamTest.class,
	QueuingServerPipeAcceptorTest.class
})
public class TestSuiteUtil {

}
