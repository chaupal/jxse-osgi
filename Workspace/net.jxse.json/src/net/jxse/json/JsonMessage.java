package net.jxse.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import net.jxta.document.MimeMediaType;
import net.jxta.endpoint.ByteArrayMessageElement;
import net.jxta.endpoint.MessageElement;

/** Opt-in application metadata. JXTA protocol advertisements retain their XML representation. */
public final class JsonMessage {
    private static final Gson GSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();
    private static final MimeMediaType JSON = new MimeMediaType("application/json");

    private JsonMessage() { }

    public static MessageElement encode(String name, JsonObject object) {
        byte[] bytes = GSON.toJson(Objects.requireNonNull(object, "object")).getBytes(StandardCharsets.UTF_8);
        return new ByteArrayMessageElement(name, JSON, bytes, null);
    }

    /** Reject malformed input, non-object payloads and elements larger than the caller's byte limit. */
    public static JsonObject decode(MessageElement element, int maxBytes) throws IOException {
        MimeMediaType type = element.getMimeType();
        String charset = type.getParameter("charset");
        if (!JSON.equals(type.getBaseMimeMediaType()) ||
                (charset != null && !"UTF-8".equalsIgnoreCase(charset))) {
            throw new IOException("Expected UTF-8 application/json");
        }
        if (element.getByteLength() > maxBytes) throw new IOException("JSON element too large");
        try (Reader reader = new InputStreamReader(element.getStream(), StandardCharsets.UTF_8.newDecoder())) {
            JsonObject object = GSON.fromJson(reader, JsonObject.class);
            if (object == null) throw new IOException("Expected JSON object");
            return object;
        } catch (JsonParseException malformed) {
            throw new IOException("Invalid JSON object", malformed);
        }
    }
}
