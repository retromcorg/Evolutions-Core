package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class CenterMessageEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "CENTER_MESSAGE";

    public String message;
    public Long durationMs;

    public CenterMessageEvent() {
    }

    public CenterMessageEvent(String message, Long durationMs) {
        this.message = message;
        this.durationMs = durationMs;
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

        if (message != null) {
            data.addProperty("message", message);
        }
        if (durationMs != null) {
            data.addProperty("durationMs", durationMs);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        message = null;
        durationMs = null;

        if (data.has("message") && !data.get("message").isJsonNull()) {
            message = data.get("message").getAsString();
        }
        if (data.has("durationMs") && !data.get("durationMs").isJsonNull()) {
            durationMs = data.get("durationMs").getAsLong();
        }
    }
}
