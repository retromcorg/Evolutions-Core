package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;


public class LMBDTokenEvent extends JsonEvent {
    // This event is used by the server to send the client a LMBD evidence token used for uploading evidence to the LMBD system.

    public static final int PROTOCOL = 1;
    public static final String TYPE = "LMBD_TOKEN";

    public String token;

    public LMBDTokenEvent() {
    }

    public LMBDTokenEvent(String token) {
        this.token = token;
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
        if (this.token != null) {
            data.addProperty("token", this.token);
        }
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        if (data.has("token")) {
            this.token = data.get("token").getAsString();
        }
    }
}
