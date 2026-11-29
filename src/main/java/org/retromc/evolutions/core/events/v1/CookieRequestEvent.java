package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Server to client. Asks for the value of one cookie visible to this server.
 * The client always answers with a COOKIE_RESPONSE carrying the same requestId.
 */
public class CookieRequestEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "COOKIE_REQUEST";

    public int requestId;
    public String key;

    public CookieRequestEvent() {
    }

    public CookieRequestEvent(int requestId, String key) {
        this.requestId = requestId;
        this.key = key;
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
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        JsonElement id = data.get("requestId");
        requestId = id != null && !id.isJsonNull() ? id.getAsInt() : 0;
        JsonElement k = data.get("key");
        key = k != null && !k.isJsonNull() ? k.getAsString() : null;
    }
}
