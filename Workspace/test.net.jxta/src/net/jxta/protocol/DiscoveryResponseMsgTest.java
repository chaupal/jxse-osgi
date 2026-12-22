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
package net.jxta.protocol;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Vector;
import net.jxta.discovery.DiscoveryService;
import net.jxta.document.MimeMediaType;
import net.jxta.document.StructuredDocument;
import net.jxta.impl.protocol.DiscoveryResponse;
import net.jxta.test.util.AdvUtil;

/**
 *  A JUnit test for DiscoveryQueryMsg
 */
public class DiscoveryResponseMsgTest {

    String attribute = "Attribute";
    String value = "Value";
    int count = 1;
    int type = DiscoveryService.PEER;

    /**
     *Constructor for the object
     *
     * @param  testName  Description of the Parameter
     */
    

    /**
     *  The main program for the DiscoveryResponseMsgTest class
     *
     * @param  args  The command line arguments
     */
    

    /**
     *  A unit test suite for JUnit
     *
     * @return    The test suite
     */
    

    @Test
    public void testConstructMessage() {
        try {
            PeerAdvertisement padv = AdvUtil.newPeerAdv("Fakey1", "0.0.0.0", 0, false);
            Vector<PeerAdvertisement> resp = new Vector<PeerAdvertisement>();

            resp.add(padv);
            Vector<Long> exp = new Vector<Long>();

            exp.add(Long.valueOf(0));

            DiscoveryResponseMsg res = new DiscoveryResponse();

            res.setDiscoveryType(type);
            res.setPeerAdvertisement(padv);
            res.setQueryAttr(attribute);
            res.setQueryValue(value);
            res.setResponses(resp);
            res.setExpirations(exp);

            StructuredDocument<?> doc = (StructuredDocument<?>) res.getDocument(MimeMediaType.XMLUTF8);

            assertNotNull(doc, "Failed to construct DiscoveryQueryMsg");

            assertEquals(attribute, res.getQueryAttr(), "Corrupted attribute");
            assertEquals(value, res.getQueryValue(), "Corrupted value");
            assertEquals(type, res.getDiscoveryType(), "Corrupted type");
            assertEquals(count, res.getResponseCount(), "Corrupted threshold");
            DiscoveryResponseMsg doctest = new DiscoveryResponse(doc);

            assertNotNull(doctest, "Failed to construct DiscoveryResponseMsg");
        } catch (Exception e) {
            e.printStackTrace();
            fail("exception thrown : " + e.getMessage());
        }
    }
}

