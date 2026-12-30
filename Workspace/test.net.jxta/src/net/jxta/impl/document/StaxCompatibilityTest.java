package net.jxta.impl.document;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import net.jxta.document.MimeMediaType;
import net.jxta.document.StructuredDocumentFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StaxCompatibilityTest {
    private LiteXMLDocument parse(String xml) throws IOException {
        return (LiteXMLDocument) StructuredDocumentFactory.newStructuredDocument(
                MimeMediaType.XMLUTF8, new StringReader(xml));
    }

    @Test void literalPrefixesAndExtensions() throws Exception {
        LiteXMLDocument ad = parse("<jxta:PA xmlns:jxta='http://jxta.org' xml:space='preserve'>"
                + "<x:Extra a='&quot;&amp;&lt;'>before<![CDATA[ & < ]]><child/>after</x:Extra></jxta:PA>");
        LiteXMLDocument copy = parse(ad.toString());
        assertEquals("jxta:PA", copy.getName());
        assertEquals("http://jxta.org", copy.getAttribute("xmlns:jxta").getValue());
        assertEquals("preserve", copy.getAttribute("xml:space").getValue());
        LiteXMLElement extension = copy.getChildren("x:Extra").nextElement();
        assertSame(copy, extension.getParent());
        assertEquals("\"&<", extension.getAttribute("a").getValue());
        assertEquals("before & < after", extension.getTextValue());
        assertEquals("child", extension.getChildren().nextElement().getName());
    }

    @Test void legacyAmpersands() throws Exception {
        String xml = "<jxta:PA><Name>A & B &#x41; &amp; C</Name></jxta:PA>";
        LiteXMLDocument bytes = new LiteXMLDocument(MimeMediaType.XMLUTF8,
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        for (LiteXMLDocument ad : new LiteXMLDocument[] {bytes, parse(xml)}) {
            assertEquals("A & B A & C", ad.getChildren().nextElement().getValue());
            assertEquals(1, java.util.Collections.list(ad.getChildren()).size());
        }
    }

    @Test void dtdDoesNotFetchExternalResources() throws Exception {
        LiteXMLDocument ad = parse("<!DOCTYPE jxta:PA SYSTEM 'file:///missing-jxta-test.dtd'><jxta:PA/>");
        assertFalse(ad.toString().contains("file:"));
        assertThrows(IOException.class, () -> parse("<!DOCTYPE ad [<!ENTITY x SYSTEM 'file:///test'>]><ad>&x;</ad>"));
        assertThrows(IOException.class, () -> parse("<ad><unclosed></ad>"));
    }

    @Test void declaredEncodingAndSupplementaryCharacters() throws Exception {
        String xml = "<?xml version='1.0' encoding='UTF-16'?><ad>東京 &#x1F310;</ad>";
        LiteXMLDocument doc = new LiteXMLDocument(new MimeMediaType("text/xml"),
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_16)));
        assertEquals("東京 🌐", parse(doc.toString()).getTextValue());
    }
}
