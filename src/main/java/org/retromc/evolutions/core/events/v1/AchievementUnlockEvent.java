package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class AchievementUnlockEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "ACHIEVEMENT_UNLOCK";

    // The numeric ID of the achievement
    public String achievementId;

    // most likely getting removed
    public String icon;

    public AchievementUnlockEvent() {}

    public AchievementUnlockEvent(String achievementId, String icon) {
        this.achievementId = achievementId;
        this.icon = icon;
    }

    @Override
    public int getProtocol() { return PROTOCOL; }

    @Override
    public String getType() { return TYPE; }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        if (achievementId != null) data.addProperty("achievementId", achievementId);
        if (icon != null) data.addProperty("icon", icon);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("achievementId") && !data.get("achievementId").isJsonNull())
            achievementId = data.get("achievementId").getAsString();
        if (data.has("icon") && !data.get("icon").isJsonNull())
            icon = data.get("icon").getAsString();
    }
}
