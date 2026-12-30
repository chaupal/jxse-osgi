package net.jxta.impl.endpoint.netty;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.LinkedList;
import java.util.List;

import net.jxta.exception.PeerGroupException;
import net.jxta.peergroup.PeerGroupID;
import net.jxta.test.util.JUnitRuleMockery;


public class NettyTransportServerTest {

    protected static final PeerGroupID PEER_GROUP_ID = PeerGroupID.defaultNetPeerGroupID;
    private NettyTransportServer server;
    private FakeEndpointService endpointService;
    private FakePeerGroup group;
    private List<InetSocketAddress> bindpoints;
    
    @org.junit.jupiter.api.extension.RegisterExtension
    public JUnitRuleMockery mockContext = new JUnitRuleMockery();

    @BeforeEach
    public void setUp() throws UnknownHostException {
        
        group = new FakePeerGroup();
        endpointService = group.endpointService;
        
        bindpoints = new LinkedList<InetSocketAddress>();
        bindpoints.add(new InetSocketAddress("127.0.0.1", 0));
        
        server = new NettyTransportServer(false, new InetSocketAddressTranslator("tcp2"), group);
    }
    
    @AfterEach
    public void tearDown() {
        if (server.isStarted()) server.beginStop();
        server.stop();
    }

    @Test
    public void testCannotStartTwice() throws UnknownHostException, PeerGroupException {
        
        server.init(bindpoints, null, false);
        server.start(group.getEndpointService());
        
        try {
            server.start(group.getEndpointService());
            fail("Expected IllegalStateException");
        } catch(IllegalStateException e) {
            assertEquals("already started", e.getMessage());
        }
    }

    @Test
    public void testStart_returnsFalseIfEndpointServiceRefusesRegistration() throws PeerGroupException {
        server.init(bindpoints, null, false);
        endpointService.refuseRegistration();
        assertFalse(server.start(endpointService));
    }
}
