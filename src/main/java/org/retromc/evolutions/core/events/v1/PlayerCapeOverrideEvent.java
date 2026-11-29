package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class PlayerCapeOverrideEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PLAYER_CAPE_OVERRIDE";

    public String username;
    public String capeUrl;

    public PlayerCapeOverrideEvent() {
    }

    public PlayerCapeOverrideEvent(String username, String capeUrl) {
        this.username = username;
        this.capeUrl = capeUrl;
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

        if (capeUrl != null) {
            data.addProperty("capeUrl", capeUrl);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("username") && !data.get("username").isJsonNull()) {
            username = data.get("username").getAsString();
        }

        if (data.has("capeUrl") && !data.get("capeUrl").isJsonNull()) {
            capeUrl = data.get("capeUrl").getAsString();
        }
    }
}
