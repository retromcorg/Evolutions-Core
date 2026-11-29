package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Server to client. Tells the client to disconnect and connect to another server.
 * TRANSFER state cookies set during this connection are carried over to the target.
 */
public class TransferEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "TRANSFER";

    public String host;
    public int port = 25565;

    public TransferEvent() {
    }

    public TransferEvent(String host, int port) {
        this.host = host;
        this.port = port;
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
        data.addProperty("host", host);
        data.addProperty("port", port);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        JsonElement h = data.get("host");
        host = h != null && !h.isJsonNull() ? h.getAsString() : null;
        JsonElement p = data.get("port");
        port = p != null && !p.isJsonNull() ? p.getAsInt() : 25565;
    }
}
