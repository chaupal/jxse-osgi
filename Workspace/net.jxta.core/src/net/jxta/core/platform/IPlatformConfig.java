package net.jxta.core.platform;

import net.jxta.document.Element;
import net.jxta.document.StructuredDocument;
import net.jxta.id.ID;
import net.jxta.peer.PeerID;

public interface IPlatformConfig {

	/**
	 *  {@inheritDoc}
	 */
	boolean equals(Object other);

	/**
	 * {@inheritDoc}
	 */
	String getAdvType();

	/**
	 * returns the name of the peer.
	 *
	 * @return String name of the peer.
	 */
	String getName();

	/**
	 * sets the name of the peer.
	 *
	 * @param name name of the peer.
	 */
	void setName(String name);

	/**
	 * Returns the id of the peer.
	 *
	 * @return PeerID the peer id
	 */
	PeerID getPeerID();

	/**
	 * Sets the peer ID to use for this peer.
	 *
	 * @param pid The peer ID to use for this peer.
	 */
	void setPeerID(PeerID pid);

	/**
	 * Returns a unique ID for that peer X group intersection. This is for
	 * indexing purposes only.
	 */
	ID getID();

	/**
	 * returns the description
	 *
	 * @return String the description
	 */
	String getDescription();

	/**
	 * Sets the description
	 *
	 * @param description the description
	 */
	void setDescription(String description);

	/**
	 * Returns the description
	 *
	 * @return the description
	 */
	StructuredDocument<?> getDesc();

	/**
	 * Sets the description
	 *
	 * @param desc the description
	 */
	void setDesc(Element<?> desc);

	/**
	 * {@inheritDoc}
	 */
	boolean addDocumentElements(StructuredDocument adv);

}