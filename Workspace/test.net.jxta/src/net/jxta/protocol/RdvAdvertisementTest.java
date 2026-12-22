/*
 * Copyright (c) 2002-2007 Sun Microsystems, Inc.  All rights reserved.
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

package net.jxta.protocol;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import net.jxta.document.Document;
import net.jxta.document.XMLDocument;
import net.jxta.id.IDFactory;
import net.jxta.document.AdvertisementFactory;
import net.jxta.document.MimeMediaType;
import net.jxta.document.StructuredDocumentFactory;

import java.net.URI;

public class RdvAdvertisementTest {

    private static final String TestName = "Testing J2SE JXTA Peer";
    private static final String TestPeerID = "urn:jxta:uuid-59616261646162614A787461503250336ACC981CFAF047CFADA8A31FC6D0B88C03";
    private static final String TestGroupID = "urn:jxta:jxta-NetGroup";

    

    

    

    @BeforeEach
    protected void setUp() {}

    // Test building an RdvAdv from XML (with optional Name)

    private void _testReadXMLWithName(Document doc) {

        // Create the advertisement
        RdvAdvertisement adv = (RdvAdvertisement) AdvertisementFactory.newAdvertisement((XMLDocument<?>) doc);

        assertNotNull(doc, "cannot create RdvAdv from template");
	
        // Check values

        assertEquals(TestName, adv.getName(), "Name is corrupted");

        assertEquals(TestPeerID, adv.getPeerID().toString(), "PeerID is corrupted");

        assertEquals(TestGroupID, adv.getGroupID().toString(), "GroupID is corrupted");
    }

    @Test
    public void testReadWXMLWithName() {
        // Build an RdvAdversitement template
        XMLDocument<?> doc = buildXMLTemplate(true);
	
        _testReadXMLWithName(doc);
    }

    // Test building an RdvAdv from XML (with optional Name)

    public void _testReadXMLWithoutName(Document doc) {
        // Create the advertisement
        RdvAdvertisement adv = (RdvAdvertisement) AdvertisementFactory.newAdvertisement((XMLDocument<?>) doc);

        assertNotNull(doc, "cannot create RdvAdv from template");
	
        // Check values

        assertNull(adv.getName(), "Name is corrupted");

        assertEquals(TestPeerID, adv.getPeerID().toString(), "PeerID is corrupted");

        assertEquals(TestGroupID, adv.getGroupID().toString(), "GroupID is corrupted");
    }

    @Test
    public void testReadXMLWithoutName() {
        // Build an RdvAdversitement template
        XMLDocument<?> doc = buildXMLTemplate(false);

        _testReadXMLWithoutName(doc);
    }

    // Test writing XML with optional Name

    @Test
    public void testWriteXMLWithName() {

        RdvAdvertisement adv = (RdvAdvertisement) AdvertisementFactory.newAdvertisement(RdvAdvertisement.getAdvertisementType());

        adv.setName(TestName);

        adv.setPeerID(IDFactory.create(URI.create(TestPeerID)));

        adv.setGroupID(IDFactory.create(URI.create(TestGroupID)));

        adv.setServiceName(TestName);

        // Check values
        assertEquals(TestName, adv.getName(), "Name is corrupted");

        assertEquals(TestPeerID, adv.getPeerID().toString(), "PeerID is corrupted");

        assertEquals(TestGroupID, adv.getGroupID().toString(), "GroupID is corrupted");

        assertEquals(TestName, adv.getServiceName(), "ServiceName is corrupted");

        // Write XML
        Document doc = adv.getDocument(MimeMediaType.XMLUTF8);

        _testReadXMLWithName(doc);
    }

    // Test writing XML without optional Name
    @Test
    public void testWriteXMLWithoutName() {

        RdvAdvertisement adv = (RdvAdvertisement) AdvertisementFactory.newAdvertisement(RdvAdvertisement.getAdvertisementType());

        adv.setPeerID(IDFactory.create(URI.create(TestPeerID)));

        adv.setGroupID(IDFactory.create(URI.create(TestGroupID)));

        adv.setServiceName(TestName);

        assertEquals(TestPeerID, adv.getPeerID().toString(), "PeerID is corrupted");

        assertEquals(TestGroupID, adv.getGroupID().toString(), "GroupID is corrupted");

        assertEquals(TestName, adv.getServiceName(), "ServiceName is corrupted");

        // Write XML
        Document doc = adv.getDocument(MimeMediaType.XMLUTF8);

        _testReadXMLWithoutName(doc);
    }

    private XMLDocument<?> buildXMLTemplate(boolean withName) {

        String xmlTemplate = null;

        xmlTemplate += "<" + RdvAdvertisement.GroupIDTag + ">";
        xmlTemplate += TestGroupID;
        xmlTemplate += "</" + RdvAdvertisement.GroupIDTag + ">";

        xmlTemplate += "<" + RdvAdvertisement.PeerIDTag + ">";
        xmlTemplate += TestPeerID;
        xmlTemplate += "</" + RdvAdvertisement.PeerIDTag + ">";

        xmlTemplate += "<" + RdvAdvertisement.ServiceNameTag + ">";
        xmlTemplate += TestName;
        xmlTemplate += "</" + RdvAdvertisement.ServiceNameTag + ">";

        if (withName) {
            xmlTemplate += "<" + RdvAdvertisement.NameTag + ">";
            xmlTemplate += TestName;
            xmlTemplate += "</" + RdvAdvertisement.NameTag + ">";
        }

        XMLDocument<?> doc = (XMLDocument<?>) StructuredDocumentFactory.newStructuredDocument(MimeMediaType.XMLUTF8
                ,
                RdvAdvertisement.getAdvertisementType(), xmlTemplate);

        assertNotNull(doc, "cannot create Structured Document for the template");

        return doc;
    }
}

