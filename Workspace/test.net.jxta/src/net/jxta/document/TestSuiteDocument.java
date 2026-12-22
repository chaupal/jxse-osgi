package net.jxta.document;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	AdvertisementTest.class,
	AdvertisementSerializableTest.class,
	DocumentTest.class,
	MimeMediaTypeTest.class
})
public class TestSuiteDocument {

}
