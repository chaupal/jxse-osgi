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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import net.jxta.document.Attribute;
import net.jxta.document.XMLElement;

/** Mutable JXTA element backed by ordered child elements and direct text runs. */
public class LiteXMLElement implements XMLElement<LiteXMLElement>, Serializable {
    private static final long serialVersionUID = 2L;
    private final LiteXMLDocument document;
    private LiteXMLElement parent;
    String name;
    private final List<Object> content = new ArrayList<>();
    private Map<String, String> attributes;

    public LiteXMLElement(LiteXMLDocument doc, String name, String value) {
        checkName(name);
        this.name = name;
        document = doc == null ? (LiteXMLDocument) this : doc;
        if (doc == null) parent = this;
        if (value != null) addText(value);
    }

    private static void checkName(String name) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Empty XML name");
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isWhitespace(c) || "<>/&=\"'?!".indexOf(c) >= 0) {
                throw new IllegalArgumentException("Invalid XML name: " + name);
            }
        }
    }

    void clearContent() {
        attributes = null;
        content.clear();
    }

    void addText(String value) {
        if (value.isEmpty()) return;
        int last = content.size() - 1;
        if (last >= 0 && content.get(last) instanceof StringBuilder) {
            ((StringBuilder) content.get(last)).append(value);
        } else {
            content.add(new StringBuilder(value));
        }
    }

    @Override public LiteXMLDocument getRoot() { return document; }
    @Override public LiteXMLElement getParent() { return parent; }
    @Override public String getName() { return name; }
    @Override public String getKey() { return name; }
    @Override public String getValue() { return getTextValue(); }

    @Override public void appendChild(LiteXMLElement child) {
        if (child.document != document || child.parent != null) {
            throw new IllegalArgumentException("Child must be unattached and belong to this document");
        }
        if (parent == null) throw new IllegalStateException("Parent is not in the document");
        child.parent = this;
        content.add(child);
    }

    @Override public Enumeration<LiteXMLElement> getChildren() { return children(null); }
    @Override public Enumeration<LiteXMLElement> getChildren(Object key) { return getChildren((String) key); }
    @Override public Enumeration<LiteXMLElement> getChildren(String key) { return children(Objects.requireNonNull(key)); }

    private Enumeration<LiteXMLElement> children(String key) {
        List<LiteXMLElement> matches = new ArrayList<>();
        for (Object part : content) {
            if (part instanceof LiteXMLElement) {
                LiteXMLElement child = (LiteXMLElement) part;
                if (key == null || key.equals(child.name)) matches.add(child);
            }
        }
        return Collections.enumeration(matches);
    }

    @Override public String getTextValue() {
        StringBuilder text = new StringBuilder();
        for (Object part : content) if (part instanceof StringBuilder) text.append(part);
        int start = 0, end = text.length();
        while (start < end && Character.isWhitespace(text.charAt(start))) start++;
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
        return text.substring(start, end);
    }

    void readAttribute(String key, String value) {
        if (attributes == null) attributes = new LinkedHashMap<>();
        attributes.put(key, value);
    }

    @Override public String addAttribute(String key, String value) {
        checkName(key);
        if (value == null) throw new IllegalArgumentException("Null attribute value");
        if (attributes == null) attributes = new LinkedHashMap<>();
        // Legacy LiteXML inserted each new attribute immediately after the name.
        if (!attributes.isEmpty() && !attributes.containsKey(key)) {
            Map<String, String> ordered = new LinkedHashMap<>();
            ordered.put(key, value);
            ordered.putAll(attributes);
            attributes = ordered;
            return null;
        }
        return attributes.put(key, value);
    }

    @Override public String addAttribute(Attribute attr) {
        return addAttribute(attr.getName(), attr.getValue());
    }

    @Override public Attribute getAttribute(String key) {
        String value = attributes == null ? null : attributes.get(key);
        return value == null ? null : new Attribute(this, key, value);
    }

    @Override public Enumeration<Attribute> getAttributes() {
        List<Attribute> result = new ArrayList<>();
        if (attributes != null) attributes.forEach((key, value) -> result.add(new Attribute(this, key, value)));
        return Collections.enumeration(result);
    }

    void write(XMLStreamWriter xml, int depth, boolean preserve) throws XMLStreamException {
        if (content.isEmpty()) xml.writeEmptyElement(name);
        else xml.writeStartElement(name);
        if (attributes != null) {
            for (Map.Entry<String, String> attr : attributes.entrySet()) {
                xml.writeAttribute(attr.getKey(), attr.getValue());
            }
            if (attributes.containsKey("xml:space")) preserve = "preserve".equals(attributes.get("xml:space"));
        }
        if (content.isEmpty()) return;
        boolean children = false;
        for (Object part : content) if (part instanceof LiteXMLElement) children = true;
        boolean format = !preserve && (!children || getTextValue().isEmpty());
        if (format && !children) {
            indent(xml, depth + 1);
            xml.writeCharacters(getTextValue());
        } else {
            for (Object part : content) {
                if (part instanceof LiteXMLElement) {
                    if (format) indent(xml, depth + 1);
                    ((LiteXMLElement) part).write(xml, depth + 1, preserve);
                } else if (!format) {
                    xml.writeCharacters(part.toString());
                }
            }
        }
        if (format) indent(xml, depth);
        xml.writeEndElement();
    }

    private static void indent(XMLStreamWriter xml, int depth) throws XMLStreamException {
        xml.writeCharacters("\n");
        for (int i = 0; i < depth; i++) xml.writeCharacters("\t");
    }

    @Override public boolean equals(Object other) {
        if (other == this) return true;
        if (!(other instanceof LiteXMLElement)) return false;
        LiteXMLElement element = (LiteXMLElement) other;
        return document == element.document && name.equals(element.name) && getTextValue().equals(element.getTextValue());
    }

    @Override public int hashCode() {
        return 31 * System.identityHashCode(document) + name.hashCode();
    }
}
