package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class QuickPlayerTeleportEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "QUICK_PLAYER_TELEPORT";

    public String username;
    public boolean success;

    public QuickPlayerTeleportEvent() {
    }

    public QuickPlayerTeleportEvent(String username, boolean success) {
        this.username = username;
        this.success = success;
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

        data.addProperty("username", username);
        data.addProperty("success", success);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        // Sender (optional)
        if (data.has("username") && !data.get("username").isJsonNull()) {
            username = data.get("username").getAsString();
        }
        if (data.has("success") && !data.get("success").isJsonNull()) {
            success = data.get("success").getAsBoolean();
        }
    }
}
