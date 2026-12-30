package net.jxta.impl.endpoint.netty;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.net.UnknownHostException;

import net.jxta.endpoint.EndpointAddress;
import net.jxta.exception.PeerGroupException;


public class NettyTransportClientTest {
    
    private NettyTransportClient client;
    private FakePeerGroup group;
    private EndpointAddress returnAddress;
    
    @BeforeEach
    public void setUp() throws UnknownHostException {
        
        group = new FakePeerGroup();
        returnAddress = new EndpointAddress("test", "10.1.1.1:12345", null, null);
        
        client = new NettyTransportClient(false, new InetSocketAddressTranslator("test"), group, returnAddress);
    }
    
    @org.junit.jupiter.api.AfterEach
    void tearDown() { client.stop(); }

    @Test
    public void testAllowsRouting() throws PeerGroupException {
        assertTrue(client.allowsRouting());
    }
    
    @Test
    public void testIsConnectionOriented() throws PeerGroupException {
        assertTrue(client.isConnectionOriented());
    }
    
    @Test
    public void testGetProtocolName() throws PeerGroupException {
        assertEquals("test", client.getProtocolName());
    }
    
    @Test
    public void testGetEndpointService_returnsInstanceFromGroup() {
        client.start(group.endpointService);
        assertSame(group.endpointService, client.getEndpointService());
    }
    
    @Test
    public void testGetProtocolName_matchesValueFromAddressTranslator() {
        assertEquals("test", client.getProtocolName());
        
        NettyTransportClient secondClient = new NettyTransportClient(false, new InetSocketAddressTranslator("test2"), group, returnAddress);
        assertEquals("test2", secondClient.getProtocolName());
        secondClient.stop();
    }
    
    @Test
    public void testStart_returnsFalseIfEndpointServiceRefusesRegistration() throws PeerGroupException {
        group.endpointService.refuseRegistration();
        assertFalse(client.start(group.endpointService));
    }
    
}
