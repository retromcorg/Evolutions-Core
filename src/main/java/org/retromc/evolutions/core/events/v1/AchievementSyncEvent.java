package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

public class AchievementSyncEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "ACHIEVEMENT_SYNC";

    // The numeric IDs of the achievements the client has unlocked.
    public List<String> achievementIds = new ArrayList<>();

    public AchievementSyncEvent() {}

    public AchievementSyncEvent(List<String> achievementIds) {
        this.achievementIds = achievementIds;
    }

    @Override
    public int getProtocol() { return PROTOCOL; }

    @Override
    public String getType() { return TYPE; }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        JsonArray idArray = new JsonArray();
        if (this.achievementIds != null) {
            for (String id : this.achievementIds) {
                idArray.add(id);
            }
        }
        data.add("achievementIds", idArray);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.achievementIds = new ArrayList<>();
        if (data.has("achievementIds") && !data.get("achievementIds").isJsonNull()) {
            JsonArray idArray = data.getAsJsonArray("achievementIds");
            for (int i = 0; i < idArray.size(); i++) {
                this.achievementIds.add(idArray.get(i).getAsString());
            }
        }
    }
}
