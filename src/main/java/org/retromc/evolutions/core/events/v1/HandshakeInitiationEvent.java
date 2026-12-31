package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// This event is sent by the server to initiate a handshake with the client after confirming a Beta Evolutions connection type.
public class HandshakeInitiationEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "HANDSHAKE_INITIATION";

    public String serverName;

    // The server plugin that runs the handshake, e.g. ECC2. Optional, older servers don't send it.
    // For display and logs only: what the server supports is in features.
    public String pluginName;

    public String pluginVersion;

    public String tablistTopText;
    public String tablistBottomText;

    // Optional URL templates for a custom skin/cape server. {username} is replaced with the player's name,
    // e.g. https://skins.example.com/api/skin/{username}
    public String skinServerUrl;
    public String capeServerUrl;

    // The player's UUID as the server knows it. Optional, older servers don't send it.
    public UUID playerUuid;

    // The Features this server has enabled. Optional: null means the server sent no list (older servers),
    // so the client can't tell and should assume the feature is there.
    public List<String> features;

    public HandshakeInitiationEvent() {
    }

    public HandshakeInitiationEvent(String serverName, String pluginVersion) {
        this.serverName = serverName;
        this.pluginVersion = pluginVersion;
    }

    public HandshakeInitiationEvent(String serverName, String pluginVersion, String tablistTopText, String tablistBottomText) {
        this.serverName = serverName;
        this.pluginVersion = pluginVersion;
        this.tablistTopText = tablistTopText;
        this.tablistBottomText = tablistBottomText;
    }

    public HandshakeInitiationEvent(String serverName, String pluginVersion, String tablistTopText, String tablistBottomText, String skinServerUrl, String capeServerUrl) {
        this.serverName = serverName;
        this.pluginVersion = pluginVersion;
        this.tablistTopText = tablistTopText;
        this.tablistBottomText = tablistBottomText;
        this.skinServerUrl = skinServerUrl;
        this.capeServerUrl = capeServerUrl;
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
        data.addProperty("serverName", serverName);

        if (pluginName != null) {
            data.addProperty("pluginName", pluginName);
        }

        if(pluginVersion != null) {
            data.addProperty("pluginVersion", pluginVersion);
        }

        if (tablistTopText != null) {
            data.addProperty("tablistTopText", tablistTopText);
        }

        if (tablistBottomText != null) {
            data.addProperty("tablistBottomText", tablistBottomText);
        }

        if (skinServerUrl != null) {
            data.addProperty("skinServerUrl", skinServerUrl);
        }

        if (capeServerUrl != null) {
            data.addProperty("capeServerUrl", capeServerUrl);
        }

        if (playerUuid != null) {
            data.addProperty("playerUuid", playerUuid.toString());
        }

        if (features != null) {
            JsonArray featureArray = new JsonArray();
            for (String feature : features) {
                featureArray.add(feature);
            }
            data.add("features", featureArray);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        serverName = data.has("serverName") ? data.get("serverName").getAsString() : null;

        if (data.has("pluginName") && !data.get("pluginName").isJsonNull()) {
            pluginName = data.get("pluginName").getAsString();
        }

        if (data.has("pluginVersion") && !data.get("pluginVersion").isJsonNull()) {
            pluginVersion = data.get("pluginVersion").getAsString();
        }

        if(data.has("tablistTopText") && !data.get("tablistTopText").isJsonNull()) {
            tablistTopText = data.get("tablistTopText").getAsString();
        }

        if(data.has("tablistBottomText") && !data.get("tablistBottomText").isJsonNull()) {
            tablistBottomText = data.get("tablistBottomText").getAsString();
        }

        if (data.has("skinServerUrl") && !data.get("skinServerUrl").isJsonNull()) {
            skinServerUrl = data.get("skinServerUrl").getAsString();
        }

        if (data.has("capeServerUrl") && !data.get("capeServerUrl").isJsonNull()) {
            capeServerUrl = data.get("capeServerUrl").getAsString();
        }

        if (data.has("playerUuid") && !data.get("playerUuid").isJsonNull()) {
            try {
                playerUuid = UUID.fromString(data.get("playerUuid").getAsString());
            } catch (IllegalArgumentException e) {
                playerUuid = null;
            }
        }

        if (data.has("features") && data.get("features").isJsonArray()) {
            features = new ArrayList<>();
            JsonArray featureArray = data.getAsJsonArray("features");
            for (int i = 0; i < featureArray.size(); i++) {
                if (!featureArray.get(i).isJsonNull()) {
                    features.add(featureArray.get(i).getAsString());
                }
            }
        }
    }
}