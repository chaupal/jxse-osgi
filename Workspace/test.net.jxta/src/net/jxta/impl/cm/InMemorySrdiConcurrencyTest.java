package net.jxta.impl.cm;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxta.peergroup.PeerGroup;

@Disabled("Should not override default constructor in junit")
public class InMemorySrdiConcurrencyTest extends AbstractSrdiIndexBackendConcurrencyTest {

	@Override
	protected SrdiAPI createBackend(PeerGroup group, String indexName) {
		return new InMemorySrdi(group, indexName);
	}

}
