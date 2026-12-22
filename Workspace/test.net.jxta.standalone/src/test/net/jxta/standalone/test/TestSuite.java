package test.net.jxta.standalone.test;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import test.net.jxta.standalone.library.DocumentTest;
import test.net.jxta.standalone.library.RefJxtaLoaderTest;

@Suite
@SelectClasses({DocumentTest.class, RefJxtaLoaderTest.class})
public class TestSuite {}
