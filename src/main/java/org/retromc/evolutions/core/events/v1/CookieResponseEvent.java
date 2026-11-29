package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Client to server. Answer to a COOKIE_REQUEST. value is null when the cookie is missing, expired or not visible to this server.
 */
public class CookieResponseEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "COOKIE_RESPONSE";

    public int requestId;
    public String key;
    public String value;

    public CookieResponseEvent() {
    }

    public CookieResponseEvent(int requestId, String key, String value) {
        this.requestId = requestId;
        this.key = key;
        this.value = value;
    }

    @Override
    public int getProtocol() {
        return PROTOCOL;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        data.addProperty("requestId", requestId);
        data.addProperty("key", key);
        data.addProperty("value", value);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        JsonElement id = data.get("requestId");
        requestId = id != null && !id.isJsonNull() ? id.getAsInt() : 0;
        JsonElement k = data.get("key");
        key = k != null && !k.isJsonNull() ? k.getAsString() : null;
        JsonElement v = data.get("value");
        value = v != null && !v.isJsonNull() ? v.getAsString() : null;
    }
}
