package net.jxta.impl.util;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	BASE64Test.class,
	LRUCacheTest.class,
	SeedingManagerTest.class,
	TimeUtilsTest.class
})
public class TestSuiteImplUtil {

}
