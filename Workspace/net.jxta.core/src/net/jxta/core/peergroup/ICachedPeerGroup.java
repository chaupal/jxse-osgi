package net.jxta.core.peergroup;

import net.jxta.peergroup.PeerGroup;

import net.jxta.core.cm.ICacheManager;

public interface ICachedPeerGroup extends PeerGroup{

	/**
	 * @return the cache manager associated with this group.
	 */
	public abstract ICacheManager getCacheManager();

}