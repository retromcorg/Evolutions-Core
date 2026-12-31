package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.protocol.ClientTypes;

import java.util.ArrayList;
import java.util.List;

// This event is sent by the client in response to a handshake request from the server to confirm communication.
// If accepted is true, the client supports the protocol and both will proceed with further communication.
// If false, the client does not support the protocol and no further communication will occur.
public class HandshakeResponseEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "HANDSHAKE_RESPONSE";

    // Sent by Beta Evolutions clients only. Servers older than client types need it, so that client keeps sending it.
    public String betaEvolutionsVersion;
    public String javaVersion;
    public String architectingSystem;
    public String operatingSystem;
    public String clientHash;
    public boolean accepted;

    // Which client this is, see ClientTypes. Optional, read it through getEffectiveClientType().
    public String clientType;
    // The client's own version, in whatever format it uses. Optional.
    public String clientVersion;
    // The Features the client implements. Null when the client sent no list (clients older than feature lists),
    // which is different from an empty list (a client that implements none).
    public List<String> features;
    // The privilege IDs the client honours, see Privileges. Null when the client sent no list.
    public List<String> privileges;

    public HandshakeResponseEvent() {
    }

    public HandshakeResponseEvent(String betaEvolutionsVersion, String javaVersion, String architectingSystem, String operatingSystem, String clientHash, boolean accepted) {
        this.betaEvolutionsVersion = betaEvolutionsVersion;
        this.javaVersion = javaVersion;
        this.architectingSystem = architectingSystem;
        this.operatingSystem = operatingSystem;
        this.clientHash = clientHash;
        this.accepted = accepted;
    }

    /**
     * The client type, with a response that has a Beta Evolutions version and no type counted as Beta Evolutions.
     * Null if the response has neither.
     */
    public String getEffectiveClientType() {
        if (clientType != null && !clientType.trim().isEmpty()) {
            return clientType.trim();
        }
        return betaEvolutionsVersion != null ? ClientTypes.BETA_EVOLUTIONS : null;
    }

    /** The client's version: clientVersion if sent, otherwise the Beta Evolutions version. */
    public String getEffectiveClientVersion() {
        return clientVersion != null ? clientVersion : betaEvolutionsVersion;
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
        addIfSet(data, "betaEvolutionsVersion", this.betaEvolutionsVersion);
        addIfSet(data, "javaVersion", this.javaVersion);
        addIfSet(data, "architectingSystem", this.architectingSystem);
        addIfSet(data, "operatingSystem", this.operatingSystem);
        addIfSet(data, "clientHash", this.clientHash);

        // Hardware IDs are gone from the protocol. Servers on core 1.0.x drop a Beta Evolutions handshake without
        // this key, so it is still sent, always empty. It is never read.
        if (this.betaEvolutionsVersion != null) {
            data.add("hardwareID", new JsonArray());
        }

        data.addProperty("accepted", this.accepted);

        addIfSet(data, "clientType", this.clientType);
        addIfSet(data, "clientVersion", this.clientVersion);
        if (this.features != null) {
            data.add("features", toArray(this.features));
        }
        if (this.privileges != null) {
            data.add("privileges", toArray(this.privileges));
        }
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.betaEvolutionsVersion = getString(data, "betaEvolutionsVersion");
        this.javaVersion = getString(data, "javaVersion");
        this.architectingSystem = getString(data, "architectingSystem");
        this.operatingSystem = getString(data, "operatingSystem");
        this.clientHash = getString(data, "clientHash");
        this.accepted = data.has("accepted") && !data.get("accepted").isJsonNull() && data.get("accepted").getAsBoolean();

        this.clientType = getString(data, "clientType");
        this.clientVersion = getString(data, "clientVersion");
        this.features = getStringList(data, "features");
        this.privileges = getStringList(data, "privileges");
    }

    private static void addIfSet(JsonObject data, String key, String value) {
        if (value != null) {
            data.addProperty(key, value);
        }
    }

    private static JsonArray toArray(List<String> values) {
        JsonArray array = new JsonArray();
        for (String value : values) {
            array.add(value);
        }
        return array;
    }

    private static String getString(JsonObject data, String key) {
        return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsString() : null;
    }

    private static List<String> getStringList(JsonObject data, String key) {
        if (!data.has(key) || !data.get(key).isJsonArray()) {
            return null;
        }
        List<String> values = new ArrayList<>();
        JsonArray array = data.getAsJsonArray(key);
        for (int i = 0; i < array.size(); i++) {
            if (!array.get(i).isJsonNull()) {
                values.add(array.get(i).getAsString());
            }
        }
        return values;
    }
}
