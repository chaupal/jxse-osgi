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

package net.jxta.impl.membership.pse;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import javax.crypto.EncryptedPrivateKeyInfo;

import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Map;

import net.jxta.document.AdvertisementFactory;
import net.jxta.document.Element;
import net.jxta.document.MimeMediaType;
import net.jxta.document.XMLDocument;
import net.jxta.id.IDFactory;
import net.jxta.peergroup.IModuleDefinitions;
import net.jxta.peergroup.PeerGroup;
import net.jxta.peergroup.core.ModuleClassID;
import net.jxta.protocol.ModuleImplAdvertisement;
import net.jxta.protocol.PeerGroupAdvertisement;
import net.jxta.credential.AuthenticationCredential;
import net.jxta.credential.Credential;
import net.jxta.impl.peergroup.StdPeerGroupParamAdv;
import net.jxta.impl.membership.pse.PSEUtils.IssuerInfo;
import net.jxta.impl.protocol.PSEConfigAdv;
import net.jxta.membership.MembershipService;


@Disabled("JXTA Configurator & PeerGroupFactory Required")
public class PSEMembershipTest {

    static PeerGroup npg = null;
    static PeerGroup pg = null;

    

    

    

    @Test
    public void testLogin() {
        try {
            MembershipService membership = (MembershipService) pg.getMembershipService();

            membership.resign();

            assertTrue((null == membership.getDefaultCredential()), "Should be null default");

            AuthenticationCredential authCred = new AuthenticationCredential(pg, "StringAuthentication", null);

            StringAuthenticator auth = null;

            try {
                auth = (StringAuthenticator) membership.apply(authCred);
            } catch (Exception failed) {
                ;
            }

            if (null != auth) {
                auth.setAuth1_KeyStorePassword("password".toCharArray());
                auth.setAuth2Identity(pg.getPeerID());
                auth.setAuth3_IdentityPassword("password".toCharArray());

                assertTrue(auth.isReadyForJoin(), "should have been ready");

                Credential newCred = membership.join(auth);

                assertTrue((null != newCred), "Should have returned a credential");

                assertTrue((newCred == membership.getDefaultCredential()), "Should be default credential");
            }
        } catch (Throwable all) {
            all.printStackTrace();
            fail("exception thrown : " + all.getMessage());
        }
    }

    // public void testInteractiveLogin() {
    // try {
    // MembershipService membership = pg.getMembershipService();
    //
    // membership.resign();
    //
    // AuthenticationCredential authCred = new AuthenticationCredential( pg, "InteractiveAuthentication", null );
    //
    // InteractiveAuthenticator auth = (InteractiveAuthenticator) membership.apply( authCred );
    //
    // if( auth.interact() ) {
    // assertTrue( "should have been ready",  auth.isReadyForJoin() );
    // membership.join( auth );
    // }
    // }   catch( Throwable all ) {
    // all.printStackTrace();
    // fail("exception thrown : " + all.getMessage());
    // }
    // }

    @Test
    public void testPKCS5() {
        try {
            IssuerInfo test = PSEUtils.genCert("test", null);

            EncryptedPrivateKeyInfo encPrivKey = PSEUtils.pkcs5_Encrypt_pbePrivateKey("password".toCharArray(), test.subjectPkey
                    ,
                    500);

            assertNotNull(encPrivKey, "Could not encrypt Private Key");

            PrivateKey decPrivKey = PSEUtils.pkcs5_Decrypt_pbePrivateKey("password".toCharArray(), test.subjectPkey.getAlgorithm()
                    ,
                    encPrivKey);

            assertNotNull(decPrivKey, "Could not decrypt Private Key");

            Arrays.equals(test.subjectPkey.getEncoded(), decPrivKey.getEncoded());

            byte[] encPrivKeyDer = encPrivKey.getEncoded();

            EncryptedPrivateKeyInfo deserialedencPrivKey = new EncryptedPrivateKeyInfo(encPrivKeyDer);

            decPrivKey = PSEUtils.pkcs5_Decrypt_pbePrivateKey("password".toCharArray(), test.subjectPkey.getAlgorithm()
                    ,
                    deserialedencPrivKey);

            assertNotNull(decPrivKey, "Could not decrypt Private Key");

            Arrays.equals(test.subjectPkey.getEncoded(), decPrivKey.getEncoded());
        } catch (Exception caught) {
            caught.printStackTrace();
            fail("exception thrown : " + caught.getMessage());
        }
    }
}
