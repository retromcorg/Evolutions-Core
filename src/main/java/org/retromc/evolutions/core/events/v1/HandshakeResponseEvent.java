package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.List;

// This event is sent by the client in response to a handshake request from the server to confirm communication.
// If accepted is true, the client supports the protocol and both will proceed with further communication.
// If false, the client does not support the protocol and no further communication will occur.
public class HandshakeResponseEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "HANDSHAKE_RESPONSE";

    public String betaEvolutionsVersion;
    public String javaVersion;
    public String architectingSystem;
    public String operatingSystem;
    public String clientHash;
    public List<String> hardwareIDs;
    public boolean accepted;

    public HandshakeResponseEvent() {
    }

    public HandshakeResponseEvent(String betaEvolutionsVersion, String javaVersion, String architectingSystem, String operatingSystem, List<String> hardwareIDs, String clientHash, boolean accepted) {
        this.betaEvolutionsVersion = betaEvolutionsVersion;
        this.javaVersion = javaVersion;
        this.architectingSystem = architectingSystem;
        this.operatingSystem = operatingSystem;
        this.clientHash = clientHash;
        this.hardwareIDs = hardwareIDs;
        this.accepted = accepted;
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
        data.addProperty("betaEvolutionsVersion", this.betaEvolutionsVersion);
        data.addProperty("javaVersion", this.javaVersion);
        data.addProperty("architectingSystem", this.architectingSystem);
        data.addProperty("operatingSystem", this.operatingSystem);
        data.addProperty("clientHash", this.clientHash);

        // Hardware IDs as JSON array
        JsonArray hwidArray = new JsonArray();
        for (String id : this.hardwareIDs) {
            hwidArray.add(id);
        }
        data.add("hardwareID", hwidArray);

        data.addProperty("accepted", this.accepted);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.betaEvolutionsVersion = data.get("betaEvolutionsVersion").getAsString();
        this.javaVersion = data.get("javaVersion").getAsString();
        this.architectingSystem = data.get("architectingSystem").getAsString();
        this.operatingSystem = data.get("operatingSystem").getAsString();
        this.clientHash = data.get("clientHash").getAsString();

        // Hardware IDs from JSON array
        this.hardwareIDs = new java.util.ArrayList<>();
        JsonArray hwidArray = data.getAsJsonArray("hardwareID");
        for (int i = 0; i < hwidArray.size(); i++) {
            this.hardwareIDs.add(hwidArray.get(i).getAsString());
        }

        this.accepted = data.get("accepted").getAsBoolean();
    }
}