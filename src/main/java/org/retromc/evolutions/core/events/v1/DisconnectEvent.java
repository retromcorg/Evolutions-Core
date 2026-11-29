package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Event sent by either the client or server to terminate communication,
 * providing a human-readable disconnection reason.
 */
public class DisconnectEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "DISCONNECT";

    // The human-readable reason for closing the connection.
    public String reason;

    public DisconnectEvent() {
    }

    public DisconnectEvent(String reason) {
        this.reason = reason;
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
        data.addProperty("reason", reason);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("reason")) {
            reason = data.get("reason").getAsString();
        }
        else {
            reason = "Unknown disconnect reason";
        }
    }
}
