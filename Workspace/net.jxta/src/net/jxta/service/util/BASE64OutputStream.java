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

import java.util.Arrays;
import java.util.Base64;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;

/**
 * An OutputStream implementation which encodes the written bytes into BASE64
 * encoded character data and writes the output to an associated text Writer.
 *
 * <p/>This implementation is not thread safe.
 *
 * @see net.jxta.service.util.BASE64InputStream
 * @see <a href="http://www.ietf.org/rfc/rfc2045.txt" target="_blank">IETF RFC 2045 <i>MIME : Format of Internet Message Bodies</i></a>
 **/
public class BASE64OutputStream extends OutputStream {

    private static final Base64.Encoder WRAPPED = Base64.getMimeEncoder(76, new byte[] { '\n' });

    /** JXTA advertisements and credentials use LF without a trailing newline. */
    public static String encodeWrapped(byte[] data) {
        return WRAPPED.encodeToString(data);
    }

    private boolean closed = false;

    /**
     *  The output writer.
     **/
    private Writer sendTo = null;

    /**
     *  Column width to breakup out.
     **/
    private final int columnWidth;

    /**
     *  Current output column.
     **/
    private int column = 0;

    private final byte[] buffer = new byte[3];
    private final byte[] encoded = new byte[4];
    private int inBuffer;

    /**
     * Construct a BASE64 Output Stream.
     *
     * @param sendTo The text Writer to which the BASE64 output will be
     * written.
     **/
    public BASE64OutputStream(Writer sendTo) {
        this(sendTo, -1);
    }

    /**
     * Construct a BASE64 Output Stream. The output will be broken into lines
     * <code>columnWidth</code> long.
     *
     * @param sendTo The text Writer to which the BASE64 output will be
     * written.
     * @param columnWidth The width of lines to break output into.
     **/
    public BASE64OutputStream(Writer sendTo, int columnWidth) {
        this.sendTo = sendTo;
        this.columnWidth = columnWidth;
    }

    /**
     *  {@inheritDoc}
     **/
    @Override
    public void write(int b) throws IOException {
        if (closed) {
            throw new IOException("OutputStream closed.");
        }

        buffer[ inBuffer++ ] = (byte) b;

        if (buffer.length == inBuffer) {
            writeBuffer();
        }
    }

    /**
     *  {@inheritDoc}
     *
     *  <p/>The output writer is <b>NOT</b> closed.
     **/
    @Override
    public void close() throws IOException {
        flush();

        closed = true;
        sendTo = null;
    }

    /**
     *  {@inheritDoc}
     **/
    @Override
    public void flush() throws IOException {
        writeBuffer();
    }

    /**
     *  Write a full or partial buffer to the output writer.
     **/
    private void writeBuffer() throws IOException {
        if (0 == inBuffer) {
            return;
        }

        // Historically a width of 72 allows a final quartet at column 72.
        if (columnWidth > 0 && column > columnWidth) {
            sendTo.write('\n');
            column = 0;
        }
        // A flush pads the current chunk without closing the caller's writer.
        Base64.getEncoder().encode(inBuffer == 3 ? buffer : Arrays.copyOf(buffer, inBuffer), encoded);
        for (byte ch : encoded) {
            sendTo.write(ch);
        }
        column += encoded.length;
        inBuffer = 0;
    }
}
