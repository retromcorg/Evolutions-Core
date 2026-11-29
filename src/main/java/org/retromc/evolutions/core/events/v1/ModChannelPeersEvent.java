package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client. The full list of other players registered on one mod channel (the receiver is not included).
 */
public class ModChannelPeersEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "MOD_CHANNEL_PEERS";

    public String channel;
    public List<Peer> peers = new ArrayList<Peer>();

    public static class Peer {
        public String username;
        public String uuid;
        public String version;

        public Peer(String username, String uuid, String version) {
            this.username = username;
            this.uuid = uuid;
            this.version = version;
        }
    }

    public ModChannelPeersEvent() {
    }

    public ModChannelPeersEvent(String channel, List<Peer> peers) {
        this.channel = channel;
        this.peers = peers;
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
        data.addProperty("channel", channel);
        JsonArray arr = new JsonArray();
        if (peers != null) {
            for (Peer p : peers) {
                JsonObject obj = new JsonObject();
                obj.addProperty("username", p.username);
                obj.addProperty("uuid", p.uuid);
                obj.addProperty("version", p.version);
                arr.add(obj);
            }
        }
        data.add("peers", arr);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        channel = data.has("channel") && !data.get("channel").isJsonNull() ? data.get("channel").getAsString() : null;
        peers = new ArrayList<Peer>();
        if (!data.has("peers") || !data.get("peers").isJsonArray()) {
            return;
        }
        for (JsonElement elem : data.getAsJsonArray("peers")) {
            if (!elem.isJsonObject()) continue;
            JsonObject obj = elem.getAsJsonObject();
            peers.add(new Peer(str(obj, "username"), str(obj, "uuid"), str(obj, "version")));
        }
    }

    private static String str(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : "";
    }
}
