package net.jxta.test.util;

import org.jmock.Mockery;
import org.jmock.lib.AssertionErrorTranslator;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Check the mock expectations after each Jupiter test. */
public class JUnitRuleMockery extends Mockery implements AfterEachCallback {
    public JUnitRuleMockery() {
        setExpectationErrorTranslator(AssertionErrorTranslator.INSTANCE);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        assertIsSatisfied();
    }
}
