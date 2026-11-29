package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class AchievementRemoveEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "ACHIEVEMENT_REMOVE";

    // The numeric ID of the achievement to revoke.
    public String achievementId;

    public AchievementRemoveEvent() {}

    public AchievementRemoveEvent(String achievementId) {
        this.achievementId = achievementId;
    }

    @Override
    public int getProtocol() { return PROTOCOL; }

    @Override
    public String getType() { return TYPE; }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        if (achievementId != null) data.addProperty("achievementId", achievementId);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("achievementId") && !data.get("achievementId").isJsonNull())
            achievementId = data.get("achievementId").getAsString();
    }
}
