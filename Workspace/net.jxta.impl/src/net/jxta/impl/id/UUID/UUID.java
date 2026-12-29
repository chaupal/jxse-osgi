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

import java.io.Serializable;
import java.nio.ByteBuffer;

/**
 * Compatibility adapter for the public JXTA UUID API. Keep the two original
 * serialized fields so existing object streams work in both directions.
 */
public final class UUID implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final UUID nullUUID = new UUID(0L, 0L);

    private final long mostSig;
    private final long leastSig;

    public UUID(long mostSig, long leastSig) {
        this.mostSig = mostSig;
        this.leastSig = leastSig;
    }

    UUID(java.util.UUID value) {
        this(value.getMostSignificantBits(), value.getLeastSignificantBits());
    }

    public UUID(byte[] bytes) {
        this(fromBytes(bytes));
    }

    static java.util.UUID fromBytes(byte[] bytes) {
        if (bytes.length != 16) {
            throw new IllegalArgumentException("bytes must be 16 bytes in length");
        }
        ByteBuffer data = ByteBuffer.wrap(bytes);
        return new java.util.UUID(data.getLong(), data.getLong());
    }

    public UUID(String uuid) {
        this(parse(uuid));
    }

    /** Reject abbreviated or shifted fields accepted by some JDK versions. */
    public static java.util.UUID parse(String text) {
        if (text.length() != 36) {
            throw new IllegalArgumentException("uuid must be 36 characters in length");
        }
        java.util.UUID value = java.util.UUID.fromString(text);
        if (!value.toString().equalsIgnoreCase(text)) {
            throw new IllegalArgumentException("Invalid UUID format");
        }
        return value;
    }

    public java.util.UUID toJavaUUID() {
        return new java.util.UUID(mostSig, leastSig);
    }

    public long getMostSignificantBits() {
        return mostSig;
    }

    public long getLeastSignificantBits() {
        return leastSig;
    }

    @Override
    public int hashCode() {
        return toJavaUUID().hashCode();
    }

    @Override
    public boolean equals(Object target) {
        return target instanceof UUID && equals((UUID) target);
    }

    public boolean equals(UUID other) {
        return other != null && mostSig == other.mostSig && leastSig == other.leastSig;
    }

    @Override
    public String toString() {
        return toJavaUUID().toString();
    }
}
