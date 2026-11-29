package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

// Its obvious
public class PaintingSelectEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PAINTING_SELECT";

    public String art;

    public PaintingSelectEvent() {
    }

    public PaintingSelectEvent(String art) {
        this.art = art;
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

        if (art != null) {
            data.addProperty("art", art);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        art = null;

        if (data.has("art") && !data.get("art").isJsonNull()) {
            art = data.get("art").getAsString();
        }
    }
}
