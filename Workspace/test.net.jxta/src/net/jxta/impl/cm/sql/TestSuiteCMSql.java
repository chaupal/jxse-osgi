package net.jxta.impl.cm.sql;

import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SelectClasses;


@Suite
@SelectClasses({
	DerbyAdvertisementCacheTest.class,
	H2AdvertisementCacheTest.class,
	H2CmConcurrencyTest.class,
})
public class TestSuiteCMSql {

}
