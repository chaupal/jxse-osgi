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

package net.jxta.impl.id.UUID;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class UUIDTest {
    private static byte[] seed() {
        byte[] bytes = new byte[16];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        return bytes;
    }

    @Test
    public void testSeq() {
        java.util.UUID first = UUIDFactory.newSeqUUID().toJavaUUID();
        java.util.UUID second = UUIDFactory.newSeqUUID().toJavaUUID();
        assertEquals(1, first.version());
        assertEquals(2, first.variant());
        assertTrue(second.timestamp() > first.timestamp());
    }

    @Test
    public void testHash() {
        assertEquals("00000000-0000-3001-8000-000000000002", UUIDFactory.newHashUUID(1, 2).toString());
        assertEquals("ffffffff-ffff-3fff-bfff-ffffffffffff", UUIDFactory.newHashUUID(-1, -1).toString());
    }

    @Test
    public void testString() {
        String text = "fedcba98-7654-3210-8000-ffffffffffff";
        UUID value = new UUID(text.toUpperCase(java.util.Locale.ROOT));
        assertEquals(text, value.toString());
        assertEquals(new UUID(text), value);
        assertEquals(java.util.UUID.fromString(text).hashCode(), value.hashCode());
        assertEquals(new UUID(new byte[16]), UUID.nullUUID);
        assertThrows(IllegalArgumentException.class, () -> new UUID("1-2-3-4-5"));
        assertThrows(IllegalArgumentException.class, () -> new UUID("0123456-789ab-cdef-0123-456789abcdef"));
        assertThrows(IllegalArgumentException.class, () -> new UUID(new byte[15]));
        assertThrows(IllegalArgumentException.class, () -> UUIDFactory.newUUID(new byte[17]));
    }

    @Test
    public void randomAndSeededIdsKeepJxtaNodeBit() {
        assertEquals("00010203-0405-0607-0809-0a0b0c0d0e0f", new UUID(seed()).toString());
        assertEquals("00010203-0405-4607-8809-8a0b0c0d0e0f", UUIDFactory.newUUID(seed()).toString());
        for (int i = 0; i < 32; i++) {
            java.util.UUID value = UUIDFactory.newUUID().toJavaUUID();
            assertEquals(4, value.version());
            assertEquals(2, value.variant());
            assertNotEquals(0L, value.getLeastSignificantBits() & 0x0000800000000000L);
        }
    }

    @Test
    public void legacyObjectStream() throws Exception {
        byte[] original = Base64.getDecoder().decode(
                "rO0ABXNyABpuZXQuanh0YS5pbXBsLmlkLlVVSUQuVVVJRAAAAAAAAAABAgACSgAIbGVhc3RTaWdKAAdtb3N0U2lneHAICQoLDA0ODwABAgMEBQYH");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(original))) {
            assertEquals(new UUID(seed()), in.readObject());
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(new UUID(seed()));
        }
        assertArrayEquals(original, bytes.toByteArray());
    }

    @Test
    public void legacyJxtaUris() throws Exception {
        PeerGroupID group = new PeerGroupID(seed());
        net.jxta.impl.id.CBID.PeerGroupID cbid = new net.jxta.impl.id.CBID.PeerGroupID(seed());
        Object[] ids = {group, new PeerID(group, seed()), new PipeID(group, seed()),
                cbid, new net.jxta.impl.id.CBID.PeerID(cbid, seed()), new net.jxta.impl.id.CBID.PipeID(cbid, seed())};
        String[] expected = {
                "urn:jxta:uuid-000102030405460788098A0B0C0D0E0F02",
                "urn:jxta:uuid-000102030405460788098A0B0C0D0E0F000102030405460788098A0B0C0D0E0F03",
                "urn:jxta:uuid-000102030405460788098A0B0C0D0E0F000102030405460788098A0B0C0D0E0F04",
                "urn:jxta:cbid-56178B86A57F4C22899A9964185C2CC902",
                "urn:jxta:cbid-56178B86A57F4C22899A9964185C2CC956178B86A57FAC22899A9964185C2CC903",
                "urn:jxta:cbid-56178B86A57F4C22899A9964185C2CC956178B86A57F4C22899A9964185C2CC904"
        };
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], ids[i].toString());
            assertEquals(ids[i], net.jxta.id.IDFactory.fromURI(java.net.URI.create(expected[i])));
        }
    }

    @Test
    public void compactPayloadPreservesFlagsAndByteOrder() throws Exception {
        IDBytes id = IDBytes.fromUniqueValue("ff00010203");
        assertEquals("FF00010203", id.toString());
        assertEquals(0xff00010200000000L, id.bytesIntoLong(0));
        int previousHash = id.hashCode();
        id.longIntoBytes(1, 0x0123456789abcdefL);
        assertEquals("FF0123456789ABCDEF03", id.toString());
        assertNotEquals(previousHash, id.hashCode());
        assertEquals(id, IDBytes.fromUniqueValue(id.toString()));
        int last = id.bytes.length - Long.BYTES;
        id.longIntoBytes(last, Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, id.bytesIntoLong(last));
        assertThrows(IndexOutOfBoundsException.class, () -> id.bytesIntoLong(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> id.longIntoBytes(last + 1, 0));
    }

    @Test
    public void bothFormatsRejectInvalidPayloads() {
        String oversized = new String(new char[IDFormat.IdByteArraySize * 2]).replace('\0', '0') + "03";
        for (String invalid : new String[] {"", "123", "GG03", "+103", oversized}) {
            assertThrows(java.net.URISyntaxException.class,
                    () -> new Instantiator().fromURNNamespaceSpecificPart("uuid-" + invalid));
            assertThrows(java.net.URISyntaxException.class,
                    () -> new net.jxta.impl.id.CBID.Instantiator().fromURNNamespaceSpecificPart("cbid-" + invalid));
        }
    }
}
