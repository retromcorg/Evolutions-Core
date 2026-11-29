package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class PlayerSkinOverrideEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PLAYER_SKIN_OVERRIDE";

    public String username;
    public String skinUrl;

    public PlayerSkinOverrideEvent() {
    }

    public PlayerSkinOverrideEvent(String username, String skinUrl) {
        this.username = username;
        this.skinUrl = skinUrl;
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

        if (skinUrl != null) {
            data.addProperty("skinUrl", skinUrl);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("username") && !data.get("username").isJsonNull()) {
            username = data.get("username").getAsString();
        }

        if (data.has("skinUrl") && !data.get("skinUrl").isJsonNull()) {
            skinUrl = data.get("skinUrl").getAsString();
        }
    }
}
