package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * A message on a mod channel. The server does not interpret the payload.
 * <p>
 * Client to server: channel, scope and payload. Scope type is ALL, WORLD, RADIUS (with radius) or PLAYERS (with players).
 * Server to client: channel, sender and payload. The sender is always set by the server.
 */
public class ModMessageEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "MOD_MESSAGE";

    public static final String SCOPE_ALL = "ALL";
    public static final String SCOPE_WORLD = "WORLD";
    public static final String SCOPE_RADIUS = "RADIUS";
    public static final String SCOPE_PLAYERS = "PLAYERS";

    public String channel;
    public JsonObject payload = new JsonObject();

    // Client to server
    public String scopeType;
    public Double radius;
    public List<String> players;

    // Server to client
    public String senderUsername;
    public String senderUuid;

    public ModMessageEvent() {
    }

    public static ModMessageEvent outgoing(String channel, String scopeType, Double radius, List<String> players, JsonObject payload) {
        ModMessageEvent event = new ModMessageEvent();
        event.channel = channel;
        event.scopeType = scopeType;
        event.radius = radius;
        event.players = players;
        event.payload = payload;
        return event;
    }

    public static ModMessageEvent relayed(String channel, String senderUsername, String senderUuid, JsonObject payload) {
        ModMessageEvent event = new ModMessageEvent();
        event.channel = channel;
        event.senderUsername = senderUsername;
        event.senderUuid = senderUuid;
        event.payload = payload;
        return event;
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

        if (scopeType != null) {
            JsonObject scope = new JsonObject();
            scope.addProperty("type", scopeType);
            if (radius != null) {
                scope.addProperty("radius", radius);
            }
            if (players != null) {
                JsonArray arr = new JsonArray();
                for (String p : players) {
                    arr.add(new JsonPrimitive(p)); // JsonArray.add(String) is missing from older Gson builds
                }
                scope.add("players", arr);
            }
            data.add("scope", scope);
        }

        if (senderUsername != null || senderUuid != null) {
            JsonObject sender = new JsonObject();
            sender.addProperty("username", senderUsername);
            sender.addProperty("uuid", senderUuid);
            data.add("sender", sender);
        }

        data.add("payload", payload != null ? payload : new JsonObject());
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        channel = data.has("channel") && !data.get("channel").isJsonNull() ? data.get("channel").getAsString() : null;
        payload = data.has("payload") && data.get("payload").isJsonObject() ? data.getAsJsonObject("payload") : new JsonObject();

        scopeType = null;
        radius = null;
        players = null;
        if (data.has("scope") && data.get("scope").isJsonObject()) {
            JsonObject scope = data.getAsJsonObject("scope");
            if (scope.has("type") && !scope.get("type").isJsonNull()) {
                scopeType = scope.get("type").getAsString();
            }
            if (scope.has("radius") && !scope.get("radius").isJsonNull()) {
                radius = scope.get("radius").getAsDouble();
            }
            if (scope.has("players") && scope.get("players").isJsonArray()) {
                players = new ArrayList<String>();
                for (JsonElement elem : scope.getAsJsonArray("players")) {
                    if (elem.isJsonPrimitive()) {
                        players.add(elem.getAsString());
                    }
                }
            }
        }

        senderUsername = null;
        senderUuid = null;
        if (data.has("sender") && data.get("sender").isJsonObject()) {
            JsonObject sender = data.getAsJsonObject("sender");
            if (sender.has("username") && !sender.get("username").isJsonNull()) {
                senderUsername = sender.get("username").getAsString();
            }
            if (sender.has("uuid") && !sender.get("uuid").isJsonNull()) {
                senderUuid = sender.get("uuid").getAsString();
            }
        }
    }
}
