package net.jxta.core.cm;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import net.jxta.document.Advertisement;
import net.jxta.document.StructuredDocument;
import net.jxta.protocol.SrdiMessage;
import net.jxta.core.service.util.TimeUtils;

@Deprecated
public interface IXIndiceAdvertisementCache {

	/**
	 * Default period in milliseconds at which expired record GC will occur.
	 */
	long DEFAULT_GC_MAX_INTERVAL = TimeUtils.ANHOUR;

	String toString();

	/**
	 * Gets the list of all the files into the given folder
	 *
	 * @param dn          contains the name of the folder
	 * @param threshold   the max number of results
	 * @param expirations List to contain expirations
	 * @return List<InputStream> containing the files
	 */
	List<InputStream> getRecords(String dn, int threshold, List<Long> expirations);

	List<InputStream> getRecords(String dn, int threshold, List<Long> expirations, boolean purge);

	void garbageCollect();

	/**
	 * Returns the relative time in milliseconds at which the file
	 * will expire.
	 *
	 * @param dn contains the name of the folder
	 * @param fn contains the name of the file
	 * @return the absolute time in milliseconds at which this
	 *         document will expire. -1 is returned if the file is not
	 *         recognized or already expired.
	 */
	long getLifetime(String dn, String fn);

	/**
	 * Returns the maximum duration in milliseconds for which this
	 * document should cached by those other than the publisher. This
	 * value is either the cache lifetime or the remaining lifetime
	 * of the document, whichever is less.
	 *
	 * @param dn contains the name of the folder
	 * @param fn contains the name of the file
	 * @return number of milliseconds until the file expires or -1 if the
	 *         file is not recognized or already expired.
	 */
	long getExpirationtime(String dn, String fn);

	/**
	 * Returns the inputStream of a specified file, in a specified dir
	 *
	 * @param dn directory name
	 * @param fn file name
	 * @return The inputStream value
	 * @throws IOException if an I/O error occurs
	 */
	InputStream getInputStream(String dn, String fn) throws IOException;

	/**
	 * Remove a file
	 *
	 * @param dn directory name
	 * @param fn file name
	 * @throws IOException if an I/O error occurs
	 */
	void remove(String dn, String fn) throws IOException;

	/** NEW
	 * Restore a saved StructuredDocument.
	 *
	 * @param dn directory name
	 * @param fn file name
	 * @return StructuredDocument containing the file
	 * @throws IOException if an I/O error occurs
	 *                     was not possible.
	 */
	StructuredDocument<?> restore(String dn, String fn) throws IOException;

	/**
	 * Restore an advertisement into a byte array.
	 *
	 * @param dn directory name
	 * @param fn file name
	 * @return byte [] containing the file
	 * @throws IOException if an I/O error occurs
	 */
	byte[] restoreBytes(String dn, String fn) throws IOException;

	/** NEW
	 * Stores a StructuredDocument in specified dir, and file name
	 *
	 * @param dn  directory name
	 * @param fn  file name
	 * @param adv Advertisement to store
	 * @throws IOException if an I/O error occurs
	 */
	void save(String dn, String fn, Advertisement adv) throws IOException;

	/**
	 * Stores a StructuredDocument in specified dir, and file name, and
	 * associated doc timeouts
	 *
	 * @param dn         directory name
	 * @param fn         file name
	 * @param adv        Advertisement to save
	 * @param lifetime   Document (local) lifetime in relative ms
	 * @param expiration Document (global) expiration time in relative ms
	 * @throws IOException Thrown if there is a problem saving the document.
	 */
	void save(String dn, String fn, Advertisement adv, long lifetime, long expiration) throws IOException;

	/**
	 * Store some bytes in specified dir, and file name, and
	 * associated doc timeouts
	 *
	 * @param dn         directory name
	 * @param fn         file name
	 * @param data       byte array to save
	 * @param lifetime   Document (local) lifetime in relative ms
	 * @param expiration Document (global) expiration time in relative ms
	 * @throws IOException Thrown if there is a problem saving the document.
	 */
	void save(String dn, String fn, byte[] data, long lifetime, long expiration) throws IOException;

	/**
	 * Search and recovers documents that contains at least
	 * a macthing pair of tag/value.
	 *
	 * @param dn          contains the name of the folder on which to
	 *                    perform the search
	 * @param value       contains the value to search on.
	 * @param attribute   attribute to search on
	 * @param threshold   threshold
	 * @param expirations List to contain expirations
	 * @return Enumeration containing of all the documents as InputStreams
	 */
	List<InputStream> search(String dn, String attribute, String value, int threshold, List<Long> expirations);

	/**
	 * returns all entries that are cached
	 *
	 * @param dn          the relative dir name
	 * @param clearDeltas if true clears the delta cache
	 * @return SrdiMessage.Entries
	 */
	List<SrdiMessage.Entry> getEntries(String dn, boolean clearDeltas);

	/**
	 * returns all entries that are added since this method was last called
	 *
	 * @param dn the relative dir name
	 * @return SrdiMessage.Entries
	 */
	List<SrdiMessage.Entry> getDeltas(String dn);

	void setTrackDeltas(boolean trackDeltas);

	/**
	 * stop the cm
	 */
	void stop();

}