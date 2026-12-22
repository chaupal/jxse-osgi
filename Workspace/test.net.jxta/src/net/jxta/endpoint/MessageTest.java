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

package net.jxta.endpoint;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import java.util.ConcurrentModificationException;


import net.jxta.document.MimeMediaType;

/**
 *
 * @author mike
 */
public class MessageTest {

    

    

    

    /**
     *   Tests Default Namespace
     **/
    @Test
    public void testMessageDefaultNamespaces() {
        Message msg1 = new Message();
        Message msg2 = new Message("default");

        assertTrue(!msg1.getDefaultNamespace().equals(msg2.getDefaultNamespace()));

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element1", "test2", null);

        msg1.addMessageElement(elm1);
        msg2.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm2);
        msg2.addMessageElement("not-default", elm2);

        assertTrue(!msg1.equals(msg2), "Messages should not be equal");
    }

    /**
     *   Tests Simple AddElement
     **/
    @Test
    public void testMessageAddGetElement() {
        Message msg1 = new Message();
        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element1", "test2", null);

        int initialModCount = msg1.getMessageModCount();

        msg1.addMessageElement(elm1);
        int firstElementModCount = msg1.getMessageModCount();

        assertTrue(initialModCount != firstElementModCount, "element was added, modcounts should differ");

        msg1.addMessageElement("not-default", elm2);
        int secondElementModCount = msg1.getMessageModCount();

        assertTrue(firstElementModCount != secondElementModCount, "element was added, modcounts should differ");

        assertTrue(elm1 == msg1.getMessageElement(null, "element1"), "message should have had an element1 in default namespace");
        assertTrue(elm2 == msg1.getMessageElement("not-default", "element1"), "message should have had an element1 in non-default namespace");
        assertTrue(null == msg1.getMessageElement("bogus"), "message should not have had an element bogus");
        assertTrue(null == msg1.getMessageElement(null, "bogus"), "message should not have had an element bogus");
        assertTrue(null == msg1.getMessageElement("not-default", "bogus"), "message should not have had an element bogus");
    }

    /**
     *    tests the clear method
     **/
    @Test
    public void testMessageClear() {
        Message msg1 = new Message();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);

        int initialModCount = msg1.getMessageModCount();

        msg1.addMessageElement(elm1);

        int afterAddModCount = msg1.getMessageModCount();

        assertTrue(initialModCount != afterAddModCount, "element was added, modcounts should differ");

        Iterator<MessageElement> elements = msg1.getMessageElements();

        assertTrue(elements.hasNext(), "message should have had an element");

        msg1.clear();

        int afterClearModCount = msg1.getMessageModCount();

        assertTrue(afterAddModCount != afterClearModCount, "cleared, modcounts should differ");

        elements = msg1.getMessageElements();

        assertTrue(!elements.hasNext(), "message should not have had an element");
    }

    /**
     *    tests the getMessageElements iterator
     **/
    @Test
    public void testMessageGetMessageElements() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();
        List<String>    namespaces = new ArrayList<String>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);

        msg1.addMessageElement(elm1);
        list.add(elm1);
        namespaces.add("");
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        namespaces.add("not-default");
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);
        namespaces.add("not-default");
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);
        namespaces.add("not-default");

        // check if all of the elements are returned
        Message.ElementIterator eachElement = msg1.getMessageElements();
        Iterator<MessageElement> eachListElement = list.iterator();
        Iterator<String> eachNamesElement = namespaces.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();
            MessageElement aListElement = eachListElement.next();

            assertTrue(eachElement.getNamespace().equals(eachNamesElement.next()), "namespaces should have matched");
            assertTrue(aElement == aListElement, "should be the same element");
            assertTrue(aElement.equals(aListElement), "elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    /**
     *    tests the getMessageElements( String ) iterator
     **/
    @Test
    public void testMessageGetMessageElementsNamed() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();
        List<String>    namespaces = new ArrayList<String>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);

        msg1.addMessageElement(elm1);
        list.add(elm1);
        namespaces.add("");
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        namespaces.add("not-default");

        // check if all of the elements are returned
        Message.ElementIterator eachElement = msg1.getMessageElements("element1");
        Iterator<MessageElement> eachListElement = list.iterator();
        Iterator<String> eachNamesElement = namespaces.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();
            MessageElement aListElement = eachListElement.next();

            assertTrue("element1".equals(aElement.getElementName()), "elements should have the same name");
            assertTrue(eachElement.getNamespace().equals(eachNamesElement.next()), "elements should be in the same namespace");
            assertTrue(aElement == aListElement, "should be the same element");
            assertTrue(aElement.equals(aListElement), "elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    /**
     *    tests the getMessageElementsOfNamespace iterator
     **/
    @Test
    public void testMessagegeGetMessageElementsOfNamespace() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);

        // check if all of the elements of the namespace "not-default" are returned.
        Message.ElementIterator eachElement = msg1.getMessageElementsOfNamespace("not-default");
        Iterator<MessageElement> eachListElement = list.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();
            MessageElement aListElement = eachListElement.next();

            assertTrue(eachElement.getNamespace().equals("not-default"), "elements should be in the same namespace");
            assertTrue(aElement == aListElement, "should be the same element");
            assertTrue(aElement.equals(aListElement), "elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    /**
     *    tests the getMessageElements Mimetype iterator
     **/
    @Test
    public void testMessagegeGetMessageElementsMimeType() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();
        MimeMediaType foo = MimeMediaType.valueOf("text/foo");
        MimeMediaType bar = MimeMediaType.valueOf("text/bar");

        MessageElement elm1 = new ByteArrayMessageElement("element1", foo, "test1".getBytes(), null);
        MessageElement elm2 = new ByteArrayMessageElement("element2", bar, "test2".getBytes(), null);

        msg1.addMessageElement(elm1);
        list.add(elm1);
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        msg1.addMessageElement("not-default", elm2);
        msg1.addMessageElement("not-default", elm2);

        // check if all of the elements matching type "foo" are returned.
        Message.ElementIterator eachElement = msg1.getMessageElements(foo);
        Iterator<MessageElement> eachListElement = list.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();

            assertTrue(eachListElement.hasNext(), "Should still be contents in the test vector.");
            MessageElement aListElement = eachListElement.next();

            assertTrue(aElement.getMimeType().equals(foo), "Should be the correct mime type");
            assertTrue(aElement == aListElement, "Should be the same element");
            assertTrue(aElement.equals(aListElement), "Elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    /**
     *    tests the getMessageElements Mimetype iterator
     **/
    @Test
    public void testMessagegeGetMessageElementsNamespaceMimeType() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();
        MimeMediaType foo = MimeMediaType.valueOf("text/foo");
        MimeMediaType bar = MimeMediaType.valueOf("text/bar");

        MessageElement elm1 = new ByteArrayMessageElement("element1", foo, "test1".getBytes(), null);
        MessageElement elm2 = new ByteArrayMessageElement("element2", bar, "test2".getBytes(), null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        msg1.addMessageElement("not-default", elm2);
        msg1.addMessageElement("not-default", elm2);

        // check if all of the elements matching type "foo" are returned.
        Message.ElementIterator eachElement = msg1.getMessageElements("not-default", foo);
        Iterator<MessageElement> eachListElement = list.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();

            assertTrue(eachListElement.hasNext(), "Should still be contents in the test vector.");
            MessageElement aListElement = eachListElement.next();

            assertTrue(aElement.getMimeType().equals(foo), "Should be the correct mime type");
            assertTrue(aElement == aListElement, "Should be the same element");
            assertTrue(aElement.equals(aListElement), "Elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    @Test
    public void testMessageGetElement() {
        Message msg1 = new Message("default");

        MessageElement elm1 = new StringMessageElement("element1", "test1", (MessageElement) null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", (MessageElement) null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);

        msg1.addMessageElement("not-default", elm2);

        // try to get back an element by name
        MessageElement elm3 = msg1.getMessageElement("element1");

        assertSame(elm3, elm1, "Did not get back the right element");

        // try to get back on in a non default name space
        elm3 = msg1.getMessageElement("element2");

        assertSame(elm3, elm2, "Did not get back the right element");

        // get an element from a named namespace
        elm3 = msg1.getMessageElement("default", "element1");

        assertSame(elm3, elm1, "Did not get back the right element");

        // get an element from a non-default named name space.
        elm3 = msg1.getMessageElement("not-default", "element1");

        assertSame(elm3, elm1, "Did not get back the right element");

        // make sure we can't get an element from a namespace its not in.
        elm3 = msg1.getMessageElement("default", "element2");

        assertNull(elm3, "Should not have gotten an element");
    }

    @Test
    public void testMessageGetNamespaces() {
        Message msg1 = new Message("default");
        Set<String> namespaces = new HashSet<String>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", (MessageElement) null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", (MessageElement) null);

        msg1.addMessageElement(elm1);
        namespaces.add("default");

        msg1.addMessageElement("not-default", elm2);
        namespaces.add("not-default");

        Iterator<String> eachNamespace = msg1.getMessageNamespaces();

        while (eachNamespace.hasNext()) {
            String aNamespace = eachNamespace.next();

            assertTrue(namespaces.remove(aNamespace));
        }

        assertTrue(namespaces.isEmpty());
    }

    /**
     *    tests the replace method
     **/
    @Test
    public void testMessageReplacement() {
        Message msg1 = new Message();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element1", "test1", null);

        int initialModCount = msg1.getMessageModCount();

        msg1.addMessageElement(elm1);

        int afterAddModCount = msg1.getMessageModCount();

        assertTrue(initialModCount != afterAddModCount, "element was added, modcounts should differ");

        Iterator<MessageElement> elements = msg1.getMessageElements();

        assertTrue(elements.hasNext(), "message should have had an element");

        assertTrue(elm1 == msg1.replaceMessageElement(elm2), "should have replaced elem1");

        int afterReplaceModCount = msg1.getMessageModCount();

        assertTrue(afterAddModCount != afterReplaceModCount, "replaced, modcounts should differ");

        elements = msg1.getMessageElements();

        assertTrue(elements.hasNext(), "message should have had an element");

        assertTrue(elm2 == elements.next(), "should have returned elm2");
    }

    /**
     *    tests the replace method
     **/
    @Test
    public void testIteratorSet() {
        Message msg1 = new Message();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element1", "test1", null);

        int initialModCount = msg1.getMessageModCount();

        msg1.addMessageElement(elm1);

        int afterAddModCount = msg1.getMessageModCount();

        assertTrue(initialModCount != afterAddModCount, "element was added, modcounts should differ");

        Message.ElementIterator elements = msg1.getMessageElements();

        assertTrue(elements.hasNext(), "message should have had an element");

        assertTrue(elm1 == elements.next(), "should have returned elm1");

        elements.set(elm2);

        int afterReplaceModCount = msg1.getMessageModCount();

        assertTrue(afterAddModCount != afterReplaceModCount, "replaced, modcounts should differ");

        elements = msg1.getMessageElements();

        assertTrue(elements.hasNext(), "message should have had an element");

        assertTrue(elm2 == elements.next(), "should have returned elm2");
    }

    /**
     *   Tests Message Element
     **/
    @Test
    public void testMessageLength() {
        Message msg1 = new Message();
        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element1", "test23", null);

        assertTrue(0 == msg1.getByteLength(), "Message should have had length 0");

        int initialModCount = msg1.getMessageModCount();

        msg1.addMessageElement(elm1);
        int firstElementModCount = msg1.getMessageModCount();

        long msgLen1 = msg1.getByteLength();

        assertTrue(msgLen1 > 0, "Message should have had length > 0");
        assertTrue(initialModCount != firstElementModCount, "element was added, modcounts should differ");

        msg1.addMessageElement("not-default", elm2);
        int secondElementModCount = msg1.getMessageModCount();

        assertTrue(firstElementModCount != secondElementModCount, "element was added, modcounts should differ");
        long msgLen2 = msg1.getByteLength();

        assertTrue(msgLen2 > msgLen1, "Message length should have increased");

        msg1.clear();

        int afterClearModCount = msg1.getMessageModCount();

        assertTrue(secondElementModCount != afterClearModCount, "cleared, modcounts should differ");

        assertTrue(0 == msg1.getByteLength(), "Message should have had length 0");
    }

    /**
     *   Tests Message Element
     **/
    @Test
    public void testMessageToString() {
        Message msg1 = new Message();

        String toString = msg1.toString();

        assertTrue(0 != toString.length(), "Message should have had a toString");
    }

    /**
     *    Test Message Element Remove
     **/
    @Test
    public void testMessageRemoveElement() {
        Message msg1 = new Message();
        List<MessageElement> list = new ArrayList<MessageElement>();
        List<String> namespaces = new ArrayList<String>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);
        namespaces.add("not-default");
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);
        namespaces.add("not-default");
        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);
        namespaces.add("not-default");

        assertTrue(msg1.removeMessageElement(elm1), "should have removed an element");

        // check if all of the elements are returned
        Message.ElementIterator eachElement = msg1.getMessageElements();
        Iterator<MessageElement> eachListElement = list.iterator();
        Iterator<String> eachNamesElement = namespaces.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();
            MessageElement aListElement = eachListElement.next();

            assertTrue(eachElement.getNamespace().equals(eachNamesElement.next()), "namespaces should have matched");
            assertTrue(aElement == aListElement, "should be the same element");
            assertTrue(aElement.equals(aListElement), "elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");

        assertTrue(!msg1.removeMessageElement("bogus", elm2), "should not have removed an element");
    }

    @Test
    public void testIssue991() {
        Message msg1 = new Message();
        List<MessageElement>    list = new ArrayList<MessageElement>();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);
        MessageElement elm3 = new StringMessageElement("element3", "test3", null);

        msg1.addMessageElement(elm1);
        list.add(elm1);

        msg1.addMessageElement("not-default", elm1);
        list.add(elm1);

        msg1.addMessageElement(elm2);
        list.add(elm2);

        msg1.addMessageElement("not-default", elm2);
        list.add(elm2);

        msg1.addMessageElement(elm3);
        list.add(elm3);

        msg1.addMessageElement("not-default", elm3);
        list.add(elm3);

        msg1.addMessageElement("not-default", elm3);
        list.add(elm3);

        // Remove an element.
        Message.ElementIterator eachElement = msg1.getMessageElements();
        Iterator<MessageElement> eachListElement = list.iterator();

        eachElement.next();
        eachListElement.next(); // "", elm1
        eachElement.next();
        eachListElement.next(); // "not-default", elm1
        eachElement.next();
        eachListElement.next(); // "", elm2
        eachElement.next();
        eachListElement.next(); // "not-default", elm2
        eachElement.next();
        eachListElement.next(); // "", elm3
        eachElement.next();
        eachListElement.next(); // "not-default", elm3
        eachElement.next();
        eachListElement.next(); // "not-default", elm3
        eachElement.remove();
        eachListElement.remove(); // should be removing elm3

        eachElement = msg1.getMessageElements();
        eachListElement = list.iterator();

        while (eachElement.hasNext()) {
            MessageElement aElement = eachElement.next();
            MessageElement aListElement = eachListElement.next();

            assertTrue(aElement == aListElement, "should be the same element");
            assertTrue(aElement.equals(aListElement), "elements should be equal");
        }

        assertTrue(!eachListElement.hasNext(), "iterators should have ended at the same time");
    }

    @Test
    public void testConcurrentMod() {
        Message msg1 = new Message();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);

        msg1.addMessageElement("not-default", elm2);

        msg1.addMessageElement("not-default", elm2);

        Iterator<MessageElement> allElems = msg1.getMessageElements();

        MessageElement elm3 = allElems.next();

        // this should cause a concurrent mod except if allElms.next() is called
        msg1.addMessageElement(elm1);

        try {
            elm3 = allElems.next();
        } catch (ConcurrentModificationException failed) {}
    }

    @Test
    public void testMessageSerialization() {
        Message msg1 = new Message();

        MessageElement elm1 = new StringMessageElement("element1", "test1", null);
        MessageElement elm2 = new StringMessageElement("element2", "test2", null);

        msg1.addMessageElement(elm1);
        msg1.addMessageElement("not-default", elm1);

        msg1.addMessageElement("not-default", elm2);

        msg1.addMessageElement("not-default", elm2);

        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();

            ObjectOutputStream oos = new ObjectOutputStream(bos);

            oos.writeObject(msg1);

            oos.close();
            bos.close();

            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(bis);

            Message msg2 = (Message) ois.readObject();

            assertTrue(msg1.equals(msg2), "Messages should have been equal()");
        } catch (Throwable failure) {
            fail("Exception during test! " + failure.getMessage());
        }

    }
}
