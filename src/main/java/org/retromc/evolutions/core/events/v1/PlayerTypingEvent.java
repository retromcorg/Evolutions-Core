package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

public class PlayerTypingEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PLAYER_TYPING";

    public Boolean typing;
    public List<TypingPlayer> players;

    public static class TypingPlayer {
        public String username;
        public String uuid;

        public TypingPlayer(String username, String uuid) {
            this.username = username;
            this.uuid = uuid;
        }
    }

    public PlayerTypingEvent() {}

    // Client to server: this player started or stopped typing
    public PlayerTypingEvent(boolean typing) {
        this.typing = typing;
    }

    // Server to client: everyone currently typing
    public PlayerTypingEvent(List<TypingPlayer> players) {
        this.players = players;
    }

    @Override
    public int getProtocol() { return PROTOCOL; }

    @Override
    public String getType() { return TYPE; }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        if (typing != null) {
            data.addProperty("typing", typing);
        }
        if (players != null) {
            JsonArray arr = new JsonArray();
            for (TypingPlayer p : players) {
                JsonObject obj = new JsonObject();
                obj.addProperty("username", p.username);
                obj.addProperty("uuid", p.uuid);
                arr.add(obj);
            }
            data.add("players", arr);
        }
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        typing = null;
        players = null;

        if (data.has("typing") && !data.get("typing").isJsonNull()) {
            typing = data.get("typing").getAsBoolean();
        }
        if (data.has("players") && data.get("players").isJsonArray()) {
            players = new ArrayList<TypingPlayer>();
            for (JsonElement elem : data.getAsJsonArray("players")) {
                if (elem.isJsonObject()) {
                    JsonObject obj = elem.getAsJsonObject();
                    String u = obj.has("username") ? obj.get("username").getAsString() : "";
                    String id = obj.has("uuid") ? obj.get("uuid").getAsString() : "";
                    players.add(new TypingPlayer(u, id));
                }
            }
        }
    }
}
