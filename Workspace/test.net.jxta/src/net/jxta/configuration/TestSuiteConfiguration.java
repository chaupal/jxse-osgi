package net.jxta.configuration;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	JxtaConfigurationTest.class,
	JxtaPeerConfigurationTest.class,
	PropertiesUtilTest.class
})
public class TestSuiteConfiguration {

}
