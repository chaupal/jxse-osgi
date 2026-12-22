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

package net.jxta.impl.id.binaryID;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;

import net.jxta.content.ContentID;
import net.jxta.id.ID;
import net.jxta.id.IDFactory;

/**
 * Tests for BinaryID and DigestID
 * net.jxta.id.BinaryIDTest
 * @author Daniel Brookshier <a HREF="mailto:turbogeek@cluck.com">turbogeek@cluck.com</a>
 */
public final class BinaryIDTest {
    

    
	
    /** Creates new DocTest */
    
    byte[] data1 = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16 };
    byte[] data2 = { 16, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16 };
    byte[] data3 = { 11, 22, 33, 44, 55, 66, 77, 88, 99, 99, 99, 99, 99, 99, 99, 99 };

    @Test
    public void testBinaryID() {
        try {
            // System.out.println("");
            byte type = BinaryID.flagGenericID;
            BinaryID one = BinaryIDFactory.newBinaryID(type, data1, false);
            // System.out.println("one:"+one);
            BinaryID two = BinaryIDFactory.newBinaryID(type, data2, true);
            // System.out.println("two:"+two);
            BinaryID three = BinaryIDFactory.newBinaryID(type, data3, false);

            // System.out.println("three:"+three);
            // Common ID tests

            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            BinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

            // Tests specific to BinaryID
            assertTrue(one.type() == two.type(), "type match one == two");
            assertTrue(one.type() == four.type(), "type match one == four");
            assertTrue(one.type() == three.type(), "type match one == three");

            BinaryID ten = BinaryIDFactory.newBinaryID(BinaryID.flagPeerGroupID, data3, false);

            // System.out.println("ten:"+ten);
            assertTrue(one.type() != ten.type(), "type match one != ten");
            assertTrue(!one.equals(ten), "objec match one != ten");

            assertTrue(one.getID().equals(two.getID()), "id match one == two");
            assertTrue(one.getID().equals(four.getID()), "id match one == four");
            assertTrue(!one.getID().equals(three.getID()), "id match one != three");

        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }

    }

    @Test
    public void testPeerGroupID() {
        try {
            //byte type = BinaryID.flagGenericID;
            PeerGroupBinaryID one = new PeerGroupBinaryID(data1, false);
            PeerGroupBinaryID two = new PeerGroupBinaryID(data2, true);
            PeerGroupBinaryID three = new PeerGroupBinaryID(data3, false);

            // Common ID tests
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PeerGroupBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

            // Create a uuid parent
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();

            one = new PeerGroupBinaryID(base, data1, false);
            two = new PeerGroupBinaryID(base, data2, true);
            three = new PeerGroupBinaryID(base, data3, false);

            // Common ID tests (with a base peer group
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

            // Try comparing a group without a base.
            PeerGroupBinaryID five = new PeerGroupBinaryID(data1, false);

            assertTrue(null == five.getParentPeerGroupID(), "simple group shouldnt have had a parent");

            assertTrue(!one.equals(five), "comparison of one != five");

            // Check that the parent == parent in the new group.
            net.jxta.impl.id.UUID.PeerGroupID base2 = (net.jxta.impl.id.UUID.PeerGroupID) one.getParentPeerGroupID();

            assertTrue(base.equals(base2), "comparison of base == base2");

            URI asURI = one.toURI();
            //String asString = one.toString();

            // System.out.println("");
            // System.out.println("one:"+one);
            // System.out.println("asURI:"+asURI);
            // System.out.println("asString:"+asString);
            assertTrue(one.toString().equals(asURI.toString()), "comparison of ID string and string of URI was not the same");

            PeerGroupBinaryID six = (PeerGroupBinaryID) IDFactory.fromURI(asURI);

            assertTrue(one.equals(six), "result of conversion to URI and back to ID was not equal to original");

            Object fromOne = one.getUniqueValue();
            Object fromTwo = two.getUniqueValue();
            Object fromThree = three.getUniqueValue();

            assertTrue(fromOne.equals(fromTwo), "comparison of getUniqueValue ");

            assertTrue(!fromOne.equals(fromThree), "comparison of getUniqueValue");
        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }

    }

    @Test
    public void testPeerID() {
        try {
            // Create a uuid parent
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();
            PeerBinaryID one = new PeerBinaryID(base, data1, false);
            PeerBinaryID two = new PeerBinaryID(base, data2, true);
            PeerBinaryID three = new PeerBinaryID(base, data3, false);

            // Common ID tests
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PeerBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

            // Check that the parent == parent in the new group.
            net.jxta.impl.id.UUID.PeerGroupID base2 = (net.jxta.impl.id.UUID.PeerGroupID) one.getPeerGroupID();

            assertTrue(base.equals(base2), "comparison of base == base2");

            URI asURI = one.toURI();
            //String asString = one.toString();

            assertTrue(one.toString().equals(asURI.toString()), "comparison of ID string and string of URI was not the same");

            PeerBinaryID six = (PeerBinaryID) IDFactory.fromURI(asURI);

            assertTrue(one.equals(six), "result of conversion to URI and back to ID was not equal to original");

            Object fromOne = one.getUniqueValue();
            Object fromTwo = two.getUniqueValue();
            Object fromThree = three.getUniqueValue();

            assertTrue(fromOne.equals(fromTwo), "comparison of getUniqueValue ");

            assertTrue(!fromOne.equals(fromThree), "comparison of getUniqueValue");
        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }
    }

    @Test
    public void testPipeID() {
        try {
            // Create a uuid parent
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();
            PipeBinaryID one = new PipeBinaryID(base, data1, false);
            PipeBinaryID two = new PipeBinaryID(base, data2, true);
            PipeBinaryID three = new PipeBinaryID(base, data3, false);

            // Common ID tests
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PipeBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

            // Check that the parent == parent in the new group.
            net.jxta.impl.id.UUID.PeerGroupID base2 = (net.jxta.impl.id.UUID.PeerGroupID) one.getPeerGroupID();

            assertTrue(base.equals(base2), "comparison of base == base2");

            URI asURI = one.toURI();
            //String asString = one.toString();

            assertTrue(one.toString().equals(asURI.toString()), "comparison of ID string and string of URI was not the same");

            PipeBinaryID six = (PipeBinaryID) IDFactory.fromURI(asURI);

            assertTrue(one.equals(six), "result of conversion to URI and back to ID was not equal to original");

            Object fromOne = one.getUniqueValue();
            Object fromTwo = two.getUniqueValue();
            Object fromThree = three.getUniqueValue();

            assertTrue(fromOne.equals(fromTwo), "comparison of getUniqueValue ");

            assertTrue(!fromOne.equals(fromThree), "comparison of getUniqueValue");
        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }
    }

    @Test
    public void testPeerGroupBinaryIDDigestID() {
        String clearTextID = "turbogeek";
        String function = "test";
        String function2 = "test-test";

        try {
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();
            DigestTool digestTool = new DigestTool();
            PeerGroupBinaryID one = digestTool.createPeerGroupID(base, clearTextID, function);
            PeerGroupBinaryID two = digestTool.createPeerGroupID(base, clearTextID, function);
            PeerGroupBinaryID three = digestTool.createPeerGroupID(base, clearTextID, function2);

            // Common ID tests
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PeerGroupBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }
    }

    @Test
    public void testPipeBinaryIDDigestID() {
        String clearTextID = "turbogeek";
        String function = "test";
        String function2 = "test-test";

        try {
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();
            DigestTool digestTool = new DigestTool();
            PipeBinaryID one = digestTool.createPipeID(base, clearTextID, function); 
            PipeBinaryID oneOne = digestTool.createPipeID(base, clearTextID, function); 
            PipeBinaryID two = digestTool.createPipeID(base, clearTextID, function);
            PipeBinaryID three = digestTool.createPipeID(base, clearTextID, function2);

            // Common ID tests
            // System.out.println("\n\nVisual URI check:\n   one.toURI: '"+one.toURI()+"'");
            // System.out.println("oneOne.toURI: '"+oneOne.toURI()+"'");
            // System.out.println("   two.gettoURIURI: '"+toURI.toURI()+"'\n");
            assertTrue(one.equals(oneOne), "comparison of one == oneOne");
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PipeBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }
    }

    @Test
    public void testPeerBinaryIDDigestID() {
        String clearTextID = "turbogeek";
        String function = "test";
        String function2 = "test-test";

        try {
            net.jxta.impl.id.UUID.PeerGroupID base = new net.jxta.impl.id.UUID.PeerGroupID();
            DigestTool digestTool = new DigestTool();
            PeerBinaryID one = digestTool.createPeerID(base, clearTextID, function);
            PeerBinaryID two = digestTool.createPeerID(base, clearTextID, function);
            PeerBinaryID three = digestTool.createPeerID(base, clearTextID, function2);

            // Common ID tests
            assertTrue(one.equals(two), "comparison of one == two");
            assertTrue(!two.equals(three), "comparison of two != three");
            assertTrue(!one.equals(three), "comparison of one != three");

            PeerBinaryID four = one;

            assertTrue(one.equals(four), "comparison of clone");

            assertTrue(one.hashCode() == two.hashCode(), "hashcode match one == two");
            assertTrue(one.hashCode() == four.hashCode(), "hashcode match one == four");
            assertTrue(one.hashCode() != three.hashCode(), "hashcode match one != three");

        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());
        }
    }

    @Test
    public void testCodatID() {
        try {
            ContentID first = IDFactory.newContentID(IDFactory.newPeerGroupID(), false );
            ContentID second = IDFactory.newContentID(IDFactory.newPeerGroupID(), false);
            ContentID third;
            ID interloper = IDFactory.newPeerID(IDFactory.newPeerGroupID());
            String  asString;
            URI     asURI;
            ID myPeerGroup;
            //boolean isStatic;

            assertTrue(first.equals(first), "comparison of a CodatID against itself failed");

            assertTrue(!first.equals(second), "comparison of two different CodatIDs should have failed");

            assertTrue(!first.equals(interloper), "comparison of different types should have failed");

            assertTrue(!interloper.equals(first), "comparison of different types should have failed");

            assertTrue(0 != first.hashCode(), "zero hashcodereturned");

            asURI = first.toURI();
            asString = first.toString();

            assertTrue(asString.equals(asURI.toString()), "comparison of ID string and string of URI was not the same");

            third = (ContentID) IDFactory.fromURI(asURI);

            assertTrue(first.equals(third), "result of conversion to URI and back to ID was not equal to original");

            myPeerGroup = first.getPeerGroupID();

            assertTrue(first.getPeerGroupID().equals(third.getPeerGroupID()), "clone of ID is not of same peergroup.");

            assertTrue(!first.isStatic(), "dynamic CodatID did not test as such.");
        } catch (Exception everything) {
            everything.printStackTrace();
            fail("caught an unexpected exception - " + everything.toString());

        }
    }
}
