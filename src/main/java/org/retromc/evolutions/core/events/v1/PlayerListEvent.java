package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.utils.TagColor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// This event is sent by the server to provide the client with a list of players currently online.
public class PlayerListEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PLAYER_LIST";


    public List<PlayerEntry> players = new ArrayList<>();

    public PlayerListEvent() {
    }

    public PlayerListEvent(List<PlayerEntry> players) {
        this.players = players;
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
        JsonArray playerArray = new JsonArray();

        for (PlayerEntry player : this.players) {
            JsonObject playerObj = new JsonObject();
            playerObj.addProperty("uuid", player.uuid.toString());
            playerObj.addProperty("username", player.username);

            if (player.displayName != null) {
                playerObj.addProperty("displayName", player.displayName);
            }

            JsonArray groupsArray = new JsonArray();
            if (player.groups != null) {
                for (String group : player.groups) {
                    groupsArray.add(group);
                }
            }
            playerObj.add("groups", groupsArray); // always present, maybe empty

            if (player.prefix != null) {
                playerObj.addProperty("prefix", player.prefix);
            }
            if (player.suffix != null) {
                playerObj.addProperty("suffix", player.suffix);
            }

            if (player.country != null) {
                playerObj.addProperty("country", player.country);
            }

            playerObj.addProperty("isBetaEvo", player.isBetaEvo);
            playerObj.addProperty("ping", player.ping);

            if (player.tagColor != null) {
                playerObj.addProperty("tagColor", player.tagColor.name());
            }

            playerObj.addProperty("isVanished", player.isVanished);

            playerObj.addProperty("isStaff", player.isStaff);

            playerArray.add(playerObj);
        }

        data.add("players", playerArray);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.players.clear();

        if (!data.has("players") || !data.get("players").isJsonArray()) {
            return;
        }

        JsonArray playerArray = data.getAsJsonArray("players");
        for (int i = 0; i < playerArray.size(); i++) {
            JsonObject playerObj = playerArray.get(i).getAsJsonObject();

            UUID uuid = UUID.fromString(playerObj.get("uuid").getAsString());
            String username = playerObj.get("username").getAsString();

            String displayName = null;
            if (playerObj.has("displayName") && !playerObj.get("displayName").isJsonNull()) {
                displayName = playerObj.get("displayName").getAsString();
            }

            List<String> groups = new ArrayList<>();
            if (playerObj.has("groups") && playerObj.get("groups").isJsonArray()) {
                JsonArray groupsArray = playerObj.getAsJsonArray("groups");
                for (int j = 0; j < groupsArray.size(); j++) {
                    groups.add(groupsArray.get(j).getAsString());
                }
            }

            String prefix = null;
            if (playerObj.has("prefix") && !playerObj.get("prefix").isJsonNull()) {
                prefix = playerObj.get("prefix").getAsString();
            }

            String suffix = null;
            if (playerObj.has("suffix") && !playerObj.get("suffix").isJsonNull()) {
                suffix = playerObj.get("suffix").getAsString();
            }

            String country = null;
            if (playerObj.has("country") && !playerObj.get("country").isJsonNull()) {
                country = playerObj.get("country").getAsString();
            }

            boolean isBetaEvo = playerObj.get("isBetaEvo").getAsBoolean();
            long ping = playerObj.get("ping").getAsLong();

            TagColor tagColor = TagColor.WHITE; // Default value, can be modified later

            if (playerObj.has("tagColor") && !playerObj.get("tagColor").isJsonNull()) {
                String colorStr = playerObj.get("tagColor").getAsString();
                try {
                    tagColor = TagColor.valueOf(colorStr.toUpperCase());
                }
                catch (IllegalArgumentException e) {
                    tagColor = TagColor.WHITE; // Fallback to default if invalid
                }
            }

            boolean isVanished = false; // Default value if not present
            if (playerObj.has("isVanished") && !playerObj.get("isVanished").isJsonNull()) {
                isVanished = playerObj.get("isVanished").getAsBoolean();
            }

            boolean isStaff = false; // Default value if not present
            if (playerObj.has("isStaff") && !playerObj.get("isStaff").isJsonNull()) {
                isStaff = playerObj.get("isStaff").getAsBoolean();
            }

            PlayerEntry playerEntry = new PlayerEntry(
                    uuid,
                    username,
                    displayName,
                    groups,
                    prefix,
                    suffix,
                    country,
                    isBetaEvo,
                    ping,
                    tagColor,
                    isVanished,
                    isStaff
            );
            this.players.add(playerEntry);
        }
    }

    public static class PlayerEntry {
        public UUID uuid;
        public String username;
        public String displayName;
        public List<String> groups;
        public String prefix;
        public String suffix;
        public String country;
        public boolean isBetaEvo;
        public long ping;
        public TagColor tagColor;
        public boolean isVanished;
        public boolean isStaff;

        public PlayerEntry(UUID uuid, String username, String displayName, List<String> groups, String prefix, String suffix, String country, boolean isBetaEvo, long ping, TagColor tagColor, boolean isVanished, boolean isStaff) {
            this.uuid = uuid;
            this.username = username;
            this.displayName = displayName;
            this.groups = groups;
            this.prefix = prefix;
            this.suffix = suffix;
            this.country = country;
            this.isBetaEvo = isBetaEvo;
            this.ping = ping;
            this.tagColor = tagColor;
            this.isVanished = isVanished;
            this.isStaff = isStaff;
        }
    }
}