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

package net.jxta.service.util;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.util.Base64;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;

/**
 *  An <code>InputStream</code> implementation which decodes BASE64 encoded
 *  data from a text <code>Reader</code>.
 *
 * <p/>This implementation is not thread safe.
 *
 *  @see net.jxta.service.util.BASE64OutputStream
 *  @see <a href="http://www.ietf.org/rfc/rfc2045.txt" target="_blank">IETF RFC 2045 <i>MIME : Format of Internet Message Bodies</i></a>
 **/
public class BASE64InputStream extends InputStream {

    private final Reader source;
    private final byte[] encoded = new byte[4];
    private final byte[] decoded = new byte[3];
    private int position;
    private int limit;
    private boolean closed;

    public BASE64InputStream(Reader source) {
        this.source = source;
    }

    /** Decode JXTA text, allowing whitespace between complete quartets. */
    public static byte[] decode(String text) throws IOException {
        if (text.length() % 4 == 0) {
            try {
                return Base64.getDecoder().decode(text);
            } catch (IllegalArgumentException ignored) {
                // Wrapped lines and separately padded chunks need the stream parser.
            }
        }
        return decode(new StringReader(text));
    }

    /** Decode and close the supplied reader. */
    public static byte[] decode(Reader reader) throws IOException {
        try (BASE64InputStream input = new BASE64InputStream(reader)) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            while (input.readQuartet()) {
                result.write(input.decoded, 0, input.limit);
            }
            return result.toByteArray();
        }
    }

    private boolean readQuartet() throws IOException {
        int ch;
        do {
            ch = source.read();
        } while (Character.isWhitespace(ch));
        if (ch == -1) {
            return false;
        }
        for (int i = 0; i < encoded.length; i++) {
            if (i > 0) {
                ch = source.read();
            }
            if (ch < 0 || ch > 127) {
                throw new IOException("Incomplete or non-ASCII Base64 quartet");
            }
            encoded[i] = (byte) ch;
        }
        try {
            limit = Base64.getDecoder().decode(encoded, decoded);
            position = 0;
            return true;
        } catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid Base64 quartet", invalid);
        }
    }

    @Override
    public int read() throws IOException {
        ensureOpen();
        if (position == limit && !readQuartet()) {
            return -1;
        }
        return decoded[position++] & 0xff;
    }

    @Override
    public int available() throws IOException {
        ensureOpen();
        return position < limit ? limit - position : (source.ready() ? 1 : 0);
    }

    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("InputStream closed.");
        }
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            closed = true;
            source.close();
        }
    }

    @Override
    public void mark(int readLimit) {
        throw new IllegalStateException("Mark not supported.");
    }
}
