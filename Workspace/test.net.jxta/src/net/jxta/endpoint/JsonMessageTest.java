package net.jxta.endpoint;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.jxta.document.MimeMediaType;
import net.jxse.json.JsonMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JsonMessageTest {
    @Test void throughWireFormat() throws Exception {
        JsonObject metadata = new JsonObject();
        metadata.addProperty("peer", "東京 & Zürich");
        metadata.addProperty("version", 1);
        Message message = new Message();
        message.addMessageElement("app", JsonMessage.encode("description", metadata));
        MimeMediaType type = WireFormatMessageFactory.DEFAULT_WIRE_MIME;
        // This isolated codec test has no peer group. Live peers use normal signed frames.
        WireFormatMessageFactory.Instantiator codec = net.jxta.impl.endpoint.WireFormatMessageBinary.INSTANTIATOR;
        WireFormatMessage wire = codec.toWireExternal(message, type, null, true, null);
        Message received = codec.fromWireExternal(wire.getStream(), type, null, true, null, false);
        MessageElement element = received.getMessageElement("app", "description");
        assertEquals(metadata, JsonMessage.decode(element, 1024));
        assertThrows(IOException.class, () -> JsonMessage.decode(element, 1));
    }

    @Test void rejectUnexpectedPayloads() {
        for (String invalid : new String[] {"null", "[]", "{unquoted:1}", "{} {}"}) {
            MessageElement element = new ByteArrayMessageElement("data", new MimeMediaType("application/json"),
                    invalid.getBytes(StandardCharsets.UTF_8), null);
            assertThrows(IOException.class, () -> JsonMessage.decode(element, 100));
        }
        assertThrows(IOException.class, () -> JsonMessage.decode(
                new ByteArrayMessageElement("data", MimeMediaType.XMLUTF8, new byte[0], null), 100));
    }
}
