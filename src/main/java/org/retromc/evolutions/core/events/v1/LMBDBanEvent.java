package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.UUID;

public class LMBDBanEvent extends JsonEvent {
    // This event is used by the server to send the client a LMBD evidence token used for uploading evidence to the LMBD system.

    public static final int PROTOCOL = 1;
    public static final String TYPE = "LMBD_BAN";

    public UUID target;
    public String targetUsername;
    public UUID admin;
    public String adminUsername;
    public String banReason;
    public Long banDuration;
    public String banId;

    public LMBDBanEvent(UUID target, String targetUsername, UUID admin, String adminUsername, String banReason, Long banDuration, String banId) {
        this.target = target;
        this.targetUsername = targetUsername;
        this.admin = admin;
        this.adminUsername = adminUsername;
        this.banReason = banReason;
        this.banDuration = banDuration;
        this.banId = banId;
    }

    public LMBDBanEvent() {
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
        data.addProperty("target", this.target.toString());
        data.addProperty("targetUsername", this.targetUsername);
        data.addProperty("admin", this.admin.toString());
        data.addProperty("adminUsername", this.adminUsername);
        data.addProperty("banReason", this.banReason);
        if (this.banDuration != null) {
            data.addProperty("banDuration", this.banDuration);
        }
        data.addProperty("banId", this.banId);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.target = UUID.fromString(data.get("target").getAsString());
        this.targetUsername = data.get("targetUsername").getAsString();
        this.admin = UUID.fromString(data.get("admin").getAsString());
        this.adminUsername = data.get("adminUsername").getAsString();
        this.banReason = data.get("banReason").getAsString();
        if (data.has("banDuration")) {
            this.banDuration = data.get("banDuration").getAsLong();
        }
        else {
            this.banDuration = null;
        }
        this.banId = data.get("banId").getAsString();
    }
}
