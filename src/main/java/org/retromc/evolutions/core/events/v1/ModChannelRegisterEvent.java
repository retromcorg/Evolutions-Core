package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Client to server. The full set of mod channels the client listens on. Each send replaces the previous set.
 */
public class ModChannelRegisterEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "MOD_CHANNEL_REGISTER";

    public List<Channel> channels = new ArrayList<Channel>();

    public static class Channel {
        public String id;
        public String version;

        public Channel(String id, String version) {
            this.id = id;
            this.version = version;
        }
    }

    public ModChannelRegisterEvent() {
    }

    public ModChannelRegisterEvent(List<Channel> channels) {
        this.channels = channels;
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
        JsonArray arr = new JsonArray();
        if (channels != null) {
            for (Channel c : channels) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", c.id);
                obj.addProperty("version", c.version);
                arr.add(obj);
            }
        }
        data.add("channels", arr);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        channels = new ArrayList<Channel>();
        if (!data.has("channels") || !data.get("channels").isJsonArray()) {
            return;
        }
        for (JsonElement elem : data.getAsJsonArray("channels")) {
            if (!elem.isJsonObject()) continue;
            JsonObject obj = elem.getAsJsonObject();
            if (!obj.has("id") || obj.get("id").isJsonNull()) continue;
            String version = obj.has("version") && !obj.get("version").isJsonNull() ? obj.get("version").getAsString() : "";
            channels.add(new Channel(obj.get("id").getAsString(), version));
        }
    }
}
