package net.jxta.configuration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.util.Properties;
import java.util.Set;


public class PropertiesUtilTest {

	private Properties testProps;
	
	@BeforeEach
	public void setUp() throws Exception {
		testProps = new Properties();
		testProps.setProperty("a", "b");
		testProps.setProperty("c", "d");
		testProps.setProperty("e", "f");
		testProps.setProperty("g", "h");
	}

	@Test
	public void testStringPropertyNames() {
		Set<String> props = PropertiesUtil.stringPropertyNames(testProps);
		assertEquals(4, props.size());
		assertTrue(props.contains("a"));
		assertTrue(props.contains("c"));
		assertTrue(props.contains("e"));
		assertTrue(props.contains("g"));
	}

}
