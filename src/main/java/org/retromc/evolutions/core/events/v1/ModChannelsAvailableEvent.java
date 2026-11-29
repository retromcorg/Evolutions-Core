package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Server to client. Tells the client the server runs the mod channel relay and which limits it enforces.
 * Clients only send MOD_CHANNEL_REGISTER / MOD_MESSAGE after receiving this.
 */
public class ModChannelsAvailableEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "MOD_CHANNELS_AVAILABLE";

    public int maxChannels = 16;
    public int maxPayloadChars = 32768;

    public ModChannelsAvailableEvent() {
    }

    public ModChannelsAvailableEvent(int maxChannels, int maxPayloadChars) {
        this.maxChannels = maxChannels;
        this.maxPayloadChars = maxPayloadChars;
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
        data.addProperty("maxChannels", maxChannels);
        data.addProperty("maxPayloadChars", maxPayloadChars);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        maxChannels = getInt(data, "maxChannels", maxChannels);
        maxPayloadChars = getInt(data, "maxPayloadChars", maxPayloadChars);
    }

    private static int getInt(JsonObject data, String key, int fallback) {
        return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsInt() : fallback;
    }
}
