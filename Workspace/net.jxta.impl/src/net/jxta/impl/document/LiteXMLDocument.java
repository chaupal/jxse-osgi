/*
 * Copyright (c) 2001-2007 Sun Microsystems, Inc.  All rights reserved.
 *
 *  The Sun Project JXTA(TM) Software License
 *
 *  Redistribution and use in source and binary forms, with or without 
 *  modification, are permitted provided that the following conditions are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice,
 *     this list of conditions and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice, 
 *     this list of conditions and the following disclaimer in the documentation 
 *     and/or other materials provided with the distribution.
 *
 *  3. The end-user documentation included with the redistribution, if any, must 
 *     include the following acknowledgment: "This product includes software 
 *     developed by Sun Microsystems, Inc. for JXTA(TM) technology." 
 *     Alternately, this acknowledgment may appear in the software itself, if 
 *     and wherever such third-party acknowledgments normally appear.
 *
 *  4. The names "Sun", "Sun Microsystems, Inc.", "JXTA" and "Project JXTA" must 
 *     not be used to endorse or promote products derived from this software 
 *     without prior written permission. For written permission, please contact 
 *     Project JXTA at http://www.jxta.org.
 *
 *  5. Products derived from this software may not be called "JXTA", nor may 
 *     "JXTA" appear in their name, without prior written permission of Sun.
 *
 *  THIS SOFTWARE IS PROVIDED ``AS IS'' AND ANY EXPRESSED OR IMPLIED WARRANTIES,
 *  INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND 
 *  FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL SUN 
 *  MICROSYSTEMS OR ITS CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, 
 *  INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT 
 *  LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, 
 *  OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF 
 *  LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING 
 *  NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, 
 *  EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 *  JXTA is a registered trademark of Sun Microsystems, Inc. in the United 
 *  States and other countries.
 *
 *  Please see the license information page at :
 *  <http://www.jxta.org/project/www/license.html> for instructions on use of 
 *  the license in source files.
 *
 *  ====================================================================
 *
 *  This software consists of voluntary contributions made by many individuals 
 *  on behalf of Project JXTA. For more information on Project JXTA, please see 
 *  http://www.jxta.org.
 *
 *  This license is based on the BSD license adopted by the Apache Foundation. 
 */

package net.jxta.impl.document;

import net.jxta.document.MimeMediaType;
import net.jxta.document.StructuredDocument;
import net.jxta.document.StructuredDocumentFactory;
import net.jxta.document.XMLDocument;

import java.io.*;
import javax.xml.stream.*;
import java.lang.reflect.UndeclaredThrowableException;

/**
 * This class is an implementation of the StructuredDocument interface using
 * the Java streaming XML API. The historical name is a service-provider contract.
 */
public class LiteXMLDocument extends LiteXMLElement implements XMLDocument<LiteXMLElement>, Serializable {
	private static final long serialVersionUID = 2L;

	/**
     * {@inheritDoc}
     */
    private final static class Instantiator implements StructuredDocumentFactory.TextInstantiator {

        // "x-" is a mime-type convention for indicating partial or provisional
        // compliance to a standard
        private static final MimeMediaType[] myTypes = {
            MimeMediaType.XML_DEFAULTENCODING, 
            MimeMediaType.valueOf("Text/x-Xml"), 
            MimeMediaType.valueOf("Application/Xml"),
            MimeMediaType.valueOf("Application/x-Xml")
        };

        // these are the file extensions which are likely to contain files of
        // the type I like.
        private static final ExtensionMapping[] myExtensions = {
            new ExtensionMapping("xml", myTypes[0]), 
            new ExtensionMapping("xml", (MimeMediaType) null) 
        };  

        /**
         * Creates new LiteXMLDocumentInstantiator
         */
        public Instantiator() {}

        /**
         * {@inheritDoc}
         */
        public MimeMediaType[] getSupportedMimeTypes() {
            return (myTypes);
        }

        /**
         * {@inheritDoc}
         */
        public ExtensionMapping[] getSupportedFileExtensions() {
            return (myExtensions);
        }

        /**
         * {@inheritDoc}
         */
        public StructuredDocument<?> newInstance(MimeMediaType mimeType, String doctype) {
            return new LiteXMLDocument(mimeType, doctype);
        }

        /**
         * {@inheritDoc}
         */
        public StructuredDocument<?> newInstance(MimeMediaType mimeType, String doctype, String value) {
            return new LiteXMLDocument(mimeType, doctype, value);
        }

        /**
         * {@inheritDoc}
         */
        public StructuredDocument<?> newInstance(MimeMediaType mimeType, InputStream source) throws IOException {
            return new LiteXMLDocument(mimeType, source);
        }

        /**
         * {@inheritDoc}
         */
        public StructuredDocument<?> newInstance(MimeMediaType mimeType, Reader source) throws IOException {
            return new LiteXMLDocument(mimeType, source);
        }
    }   

    /**
     * The instantiator for instances of our documents.
     */
    public static final StructuredDocumentFactory.TextInstantiator INSTANTIATOR = new Instantiator();

    private final MimeMediaType mimeType;
    private boolean hasDocType;

    LiteXMLDocument(MimeMediaType type, String name) {
        this(type, name, null);
    }

    LiteXMLDocument(MimeMediaType type, String name, String value) {
        super(null, name, null);
        mimeType = type;
        hasDocType = true;
        if (value == null) return;
        // The root-value overload historically accepts an XML fragment (e.g. RdvAdvertisement).
        if (value.indexOf('<') >= 0 || value.indexOf('&') >= 0) {
            String wrapped = "<" + name + ">" + value + "</" + name + ">";
            try {
                parse(inputFactory().createXMLStreamReader(new StringReader(wrapped)));
                return;
            } catch (XMLStreamException invalidFragment) {
                // A plain description can also contain literal angle brackets and ampersands.
                clearContent();
            }
        }
        addText(value);
    }

    // Only malformed legacy input needs a retry. Bound the retained prefix for large documents.
    private static final int LEGACY_LIMIT = 65536;

    LiteXMLDocument(MimeMediaType type, InputStream input) throws IOException {
        super(null, "root", null);
        mimeType = type;
        String charset = type.getParameter("charset");
        XMLInputFactory factory = inputFactory();
        InputStream source = new BufferedInputStream(input) {
            @Override public void close() { } // Caller owns the stream.
        };
        source.mark(LEGACY_LIMIT);
        try {
            parse(charset == null ? factory.createXMLStreamReader(source)
                    : factory.createXMLStreamReader(source, charset));
        } catch (XMLStreamException ex) {
            // Repair only ASCII-compatible XML, preserving the original byte encoding and BOM.
            try {
                source.reset();
                String fixed = repair(new InputStreamReader(source, java.nio.charset.StandardCharsets.ISO_8859_1));
                if (fixed != null) {
                    InputStream retry = new ByteArrayInputStream(fixed.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
                    parse(charset == null ? factory.createXMLStreamReader(retry)
                            : factory.createXMLStreamReader(retry, charset));
                    return;
                }
            } catch (IOException | XMLStreamException retry) {
                ex.addSuppressed(retry);
            }
            throw new IOException("Invalid JXTA XML", ex);
        }
    }

    LiteXMLDocument(MimeMediaType type, Reader input) throws IOException {
        super(null, "root", null);
        mimeType = type;
        Reader source = input.markSupported() ? input : new BufferedReader(input);
        source.mark(LEGACY_LIMIT);
        try {
            parse(inputFactory().createXMLStreamReader(new FilterReader(source) {
                @Override public void close() { }
            }));
        } catch (XMLStreamException ex) {
            try {
                source.reset();
                String fixed = repair(source);
                if (fixed != null) {
                    parse(inputFactory().createXMLStreamReader(new StringReader(fixed)));
                    return;
                }
            } catch (IOException | XMLStreamException retry) {
                ex.addSuppressed(retry);
            }
            throw new IOException("Invalid JXTA XML", ex);
        }
    }

    private String repair(Reader source) throws IOException {
        StringBuilder text = new StringBuilder();
        char[] block = new char[2048];
        for (int count; (count = source.read(block)) != -1;) {
            if (text.length() + count > LEGACY_LIMIT) return null;
            text.append(block, 0, count);
        }
        String xml = text.toString();
        if (xml.contains("<![CDATA[") || xml.contains("<!ENTITY")) return null;
        String fixed = xml.replaceAll("&(?=[ \\t\\r\\n])", "&amp;");
        if (fixed.equals(xml)) return null;
        clearContent();
        hasDocType = false;
        return fixed;
    }

    private static XMLInputFactory inputFactory() {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        // Legacy JXTA elements can have a literal prefix without an xmlns declaration.
        factory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, false);
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        factory.setXMLResolver((publicId, systemId, base, namespace) -> {
            throw new XMLStreamException("External resources are disabled");
        });
        return factory;
    }

    private void parse(XMLStreamReader reader) throws XMLStreamException {
        LiteXMLElement current = null;
        int depth = 0;
        try {
            while (reader.hasNext()) {
                switch (reader.next()) {
                    case XMLStreamConstants.DTD:
                        // Re-emit only a local declaration, never an external identifier.
                        hasDocType = true;
                        break;
                    case XMLStreamConstants.START_ELEMENT:
                        if (++depth > 256) throw new XMLStreamException("XML nesting exceeds 256 levels");
                        if (current == null) {
                            name = reader.getLocalName();
                            current = this;
                        } else {
                            LiteXMLElement child = createElement(reader.getLocalName());
                            current.appendChild(child);
                            current = child;
                        }
                        for (int i = 0; i < reader.getAttributeCount(); i++) {
                            String prefix = reader.getAttributePrefix(i);
                            String key = reader.getAttributeLocalName(i);
                            if (prefix != null && !prefix.isEmpty()) key = prefix + ":" + key;
                            current.readAttribute(key, reader.getAttributeValue(i));
                        }
                        break;
                    case XMLStreamConstants.CHARACTERS:
                    case XMLStreamConstants.CDATA:
                    case XMLStreamConstants.SPACE:
                        if (current != null) current.addText(reader.getText());
                        break;
                    case XMLStreamConstants.ENTITY_REFERENCE:
                        throw new XMLStreamException("Unsupported entity reference");
                    case XMLStreamConstants.END_ELEMENT:
                        current = --depth == 0 ? null : current.getParent();
                        break;
                    default:
                        break;
                }
            }
        } finally {
            reader.close();
        }
    }

    public String toString() {

        try {
            StringWriter stringOut = new StringWriter();

            sendToWriter(stringOut);

            stringOut.close();

            return stringOut.toString();
        } catch (IOException caught) {
            throw new UndeclaredThrowableException(caught);
        }
    }

    /**
     * {@inheritDoc}
     */
    public MimeMediaType getMimeType() {
        return mimeType;
    }

    /**
     * {@inheritDoc}
     */
    public String getFileExtension() {
        return TextDocumentCommon.Utils.getExtensionForMime(INSTANTIATOR.getSupportedFileExtensions(), getMimeType());
    }

    /**
     * {@inheritDoc}
     */
    public LiteXMLElement createElement(Object key) {
        return createElement(key, null);
    }

    /**
     * {@inheritDoc}
     */
    public LiteXMLElement createElement(Object key, Object val) {
        if (!(key instanceof String)) {
            throw new ClassCastException(key.getClass().getName() + " not supported by createElement as key.");
        }

        if ((null != val) && !(val instanceof String)) {
            throw new ClassCastException(val.getClass().getName() + " not supported by createElement as value.");
        }

        return createElement((String) key, (String) val);
    }

    /**
     * {@inheritDoc}
     */
    public LiteXMLElement createElement(String name) {
        return createElement(name, (String) null);
    }

    /**
     * {@inheritDoc}
     */
    public LiteXMLElement createElement(String name, String val) {
        return new LiteXMLElement(this, name, val);
    }

    public Reader getReader() {
        return new StringReader(toString());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LiteXMLDocument getRoot() {
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public InputStream getStream() throws IOException {
        String charset = mimeType.getParameter("charset");

        if (charset == null) {
            return new ByteArrayInputStream(toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } else {
            return new ByteArrayInputStream(toString().getBytes(charset));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void sendToWriter(Writer writer) throws IOException {
        try {
            XMLStreamWriter xml = XMLOutputFactory.newFactory().createXMLStreamWriter(writer);
            String charset = mimeType.getParameter("charset");
            if (charset == null) xml.writeStartDocument("1.0");
            else xml.writeStartDocument(charset, "1.0");
            xml.writeCharacters("\n");
            if (hasDocType) {
                xml.writeDTD("<!DOCTYPE " + name + ">");
                xml.writeCharacters("\n");
            }
            write(xml, 0, false);
            xml.writeCharacters("\n");
            xml.writeEndDocument();
            xml.flush();
        } catch (XMLStreamException ex) {
            throw new IOException("Cannot write JXTA XML", ex);
        }
    }

    public void sendToStream(OutputStream stream) throws IOException {
        String charset = mimeType.getParameter("charset");

        Writer osw;

        if (charset == null) {
            osw = new OutputStreamWriter(stream, java.nio.charset.StandardCharsets.UTF_8);
        } else {
            osw = new OutputStreamWriter(stream, charset);
        }

        Writer out = new BufferedWriter(osw);

        sendToWriter(out);
        out.flush();
    }
}
