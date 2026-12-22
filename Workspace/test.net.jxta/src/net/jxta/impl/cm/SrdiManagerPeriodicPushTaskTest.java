package net.jxta.impl.cm;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import net.jxta.impl.cm.SrdiManager.SrdiPushEntriesInterface;

import org.jmock.Expectations;

public class SrdiManagerPeriodicPushTaskTest {

    private static final long PUSH_INTERVAL = 10000L;
    
    private SrdiPushEntriesInterface srdiInterfaceMock;
    private ScheduledExecutorService executorServiceMock;
    private ScheduledFuture<?> runHandleMock;
    
    private SrdiManagerPeriodicPushTask pushTask;
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.jxta.test.util.JUnitRuleMockery mockery = new net.jxta.test.util.JUnitRuleMockery();

    @BeforeEach
    public void setUp() throws Exception {
        
        srdiInterfaceMock = mockery.mock(SrdiPushEntriesInterface.class);
        executorServiceMock = mockery.mock(ScheduledExecutorService.class);
        runHandleMock = mockery.mock(ScheduledFuture.class);
        
        pushTask = new SrdiManagerPeriodicPushTask("testHandler", srdiInterfaceMock, executorServiceMock, PUSH_INTERVAL);
    }
    
    @AfterEach
    public void tearDown() throws Exception {
        
    }
    @Test
    public void testExecutesSelfOnStart() {
        checkStartPushTask();
    }

    private void checkStartPushTask() {
        mockery.checking(new Expectations() {{
            oneOf(executorServiceMock).scheduleWithFixedDelay(pushTask, 0L, PUSH_INTERVAL, TimeUnit.MILLISECONDS); will(returnValue(runHandleMock));
        }});
        
        pushTask.start();
    }
    @Test
    public void testPushesAllEntriesOnFirstRun() {
        checkStartPushTask();
        
        mockery.checking(new Expectations() {{
            oneOf(srdiInterfaceMock).pushEntries(true);
        }});
        
        pushTask.run();
    }
    @Test
    public void testPushesDeltasAfterPushingAllEntries() {
        checkStartPushTask();
        
        mockery.checking(new Expectations() {{
            oneOf(srdiInterfaceMock).pushEntries(true);
        }});
        
        pushTask.run();
        
        mockery.checking(new Expectations() {{
            oneOf(srdiInterfaceMock).pushEntries(false);
        }});
        
        pushTask.run();
    }
    
    @Test
        public void testCancelsSelfOnStop() {
        checkStartPushTask();
        checkSelfCancelsOnStop();
    }

    private void checkSelfCancelsOnStop() {
        mockery.checking(new Expectations() {{
            oneOf(runHandleMock).cancel(false);
        }});
        pushTask.stop();
    }

    @Test
    public void testPushesAllEntriesAfterRestart() {
        checkStartPushTask();
        checkSelfCancelsOnStop();
        checkStartPushTask();
        
        mockery.checking(new Expectations() {{
            oneOf(srdiInterfaceMock).pushEntries(true);
        }});
        
        pushTask.run();
    }
    
    @Test
    public void testMultipleStartCallsIgnored() {
        checkStartPushTask();
        
        mockery.checking(new Expectations() {{
            never(executorServiceMock);
        }});
        
        pushTask.start();
    }
    
}
