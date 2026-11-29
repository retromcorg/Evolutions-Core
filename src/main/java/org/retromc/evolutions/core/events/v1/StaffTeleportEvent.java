package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class StaffTeleportEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "STAFF_TELEPORT";

    public double x;
    public double y;
    public double z;
    public float yaw;
    public float pitch;

    public StaffTeleportEvent() {
    }

    public StaffTeleportEvent(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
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

        data.addProperty("x", x);
        data.addProperty("y", y);
        data.addProperty("z", z);
        data.addProperty("yaw", yaw);
        data.addProperty("pitch", pitch);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        // Sender (optional)
        if (data.has("x") && !data.get("x").isJsonNull()) {
            x = data.get("x").getAsDouble();
        }
        if (data.has("y") && !data.get("y").isJsonNull()) {
            y = data.get("y").getAsDouble();
        }
        if (data.has("z") && !data.get("z").isJsonNull()) {
            z = data.get("z").getAsDouble();
        }
        if (data.has("yaw") && !data.get("yaw").isJsonNull()) {
            yaw = data.get("yaw").getAsFloat();
        }
        if (data.has("pitch") && !data.get("pitch").isJsonNull()) {
            pitch = data.get("pitch").getAsFloat();
        }
    }
}
