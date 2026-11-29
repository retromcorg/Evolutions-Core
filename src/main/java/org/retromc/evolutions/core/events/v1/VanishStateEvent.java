package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

public class VanishStateEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "VANISH_STATE";

    public boolean state;

    public VanishStateEvent() {
    }

    public VanishStateEvent(boolean state) {
        this.state = state;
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

        data.addProperty("state", state);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        // Sender (optional)
        if (data.has("state") && !data.get("state").isJsonNull()) {
            state = data.get("state").getAsBoolean();
        }
    }
}
