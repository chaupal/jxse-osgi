package net.jxta.impl.document;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import net.jxta.document.MimeMediaType;
import net.jxta.impl.endpoint.msgframing.MessagePackageHeader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocumentTransportTest {
    @Test void fragmentedHeaders() throws Exception {
        MessagePackageHeader sent = new MessagePackageHeader();
        sent.setContentLengthHeader(13);
        sent.setContentTypeHeader(MimeMediaType.AOS);
        String name = String.join("", Collections.nCopies(100, "é"));
        sent.addHeader(name, new byte[2048]);
        assertThrows(IllegalArgumentException.class, () -> sent.addHeader(name + name, "x"));
        ByteBuffer data = sent.getByteBuffer().order(ByteOrder.LITTLE_ENDIAN);
        MessagePackageHeader received = new MessagePackageHeader();
        data.limit(data.capacity() - 1);
        assertFalse(received.readHeader(data));
        assertEquals(0, data.position());
        data.limit(data.capacity());
        assertTrue(received.readHeader(data));
        assertEquals(13, received.getContentLengthHeader());
        assertEquals(2048, received.getHeader(name).next().getValue().length);
        assertEquals(13, new MessagePackageHeader(new ByteArrayInputStream(data.array())).getContentLengthHeader());
    }

    @Test void invalidLength() {
        MessagePackageHeader header = new MessagePackageHeader();
        header.addHeader("content-length", new byte[1]);
        header.setContentTypeHeader(MimeMediaType.AOS);
        ByteBuffer bytes = header.getByteBuffer();
        assertThrows(IOException.class, () -> new MessagePackageHeader().readHeader(bytes));
        assertEquals(0, bytes.position());
        assertThrows(IOException.class, () -> new MessagePackageHeader(new ByteArrayInputStream(bytes.array())));
    }

    @Test void xmlEncoding() throws Exception {
        String xml = "<?xml version='1.0' encoding='UTF-16'?><ad>東京</ad>";
        assertTrue(DOMXMLDocument.INSTANTIATOR.newInstance(new MimeMediaType("text/xml"),
            new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_16))).toString().contains("東京"));
    }

    @Test void externalDtdIsNotLoaded() throws Exception {
        String xml = "<!DOCTYPE ad SYSTEM 'file:///missing-jxta-test.dtd'><ad>ok</ad>";
        assertTrue(DOMXMLDocument.INSTANTIATOR.newInstance(MimeMediaType.XMLUTF8,
            new StringReader(xml)).toString().contains("ok"));
    }
}
