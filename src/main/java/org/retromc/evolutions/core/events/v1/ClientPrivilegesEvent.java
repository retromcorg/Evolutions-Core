package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.privileges.ClientPrivilege;
import org.retromc.evolutions.core.privileges.Privileges;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Event sent by the server to inform the client which privileges are enabled/disabled
 * for this player/session.
 * <p>
 * Privileges travel by ID, see {@link Privileges}. The event keeps IDs it doesn't know, so a privilege another
 * client or a newer version defines isn't lost on the way through. The receiver merges the event into the state it
 * holds: a privilege that isn't in the event is left as it was.
 */
public class ClientPrivilegesEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "CLIENT_PRIVILEGES";

    /** Most privileges read from one event. The rest are dropped. */
    public static final int MAX_PRIVILEGES = 512;

    private final Map<String, Boolean> privileges = new LinkedHashMap<String, Boolean>();

    public ClientPrivilegesEvent() {
    }

    public ClientPrivilegesEvent(Map<ClientPrivilege, Boolean> privileges) {
        if (privileges != null) {
            for (Map.Entry<ClientPrivilege, Boolean> entry : privileges.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    this.privileges.put(entry.getKey().name(), entry.getValue());
                }
            }
        }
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
        JsonObject privsObj = new JsonObject();

        for (Map.Entry<String, Boolean> entry : this.privileges.entrySet()) {
            privsObj.addProperty(entry.getKey(), entry.getValue());
        }

        data.add("privileges", privsObj);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.privileges.clear();

        if (!data.has("privileges") || !data.get("privileges").isJsonObject()) {
            return;
        }

        for (Map.Entry<String, JsonElement> entry : data.getAsJsonObject("privileges").entrySet()) {
            if (this.privileges.size() >= MAX_PRIVILEGES) {
                break;
            }
            JsonElement value = entry.getValue();
            if (Privileges.isValidId(entry.getKey()) && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                this.privileges.put(entry.getKey(), value.getAsBoolean());
            }
        }
    }

    /** The privileges in this event that are {@link ClientPrivilege} values. */
    public Map<ClientPrivilege, Boolean> getPrivileges() {
        EnumMap<ClientPrivilege, Boolean> known = new EnumMap<ClientPrivilege, Boolean>(ClientPrivilege.class);
        for (Map.Entry<String, Boolean> entry : this.privileges.entrySet()) {
            ClientPrivilege privilege = Privileges.builtIn(entry.getKey());
            if (privilege != null) {
                known.put(privilege, entry.getValue());
            }
        }
        return known;
    }

    /** Every privilege in this event by ID, including ones this library doesn't define. */
    public Map<String, Boolean> getAllById() {
        return new LinkedHashMap<String, Boolean>(this.privileges);
    }

    public void setPrivilege(ClientPrivilege privilege, boolean enabled) {
        this.privileges.put(privilege.name(), enabled);
    }

    /**
     * @throws IllegalArgumentException if the ID is neither a {@link ClientPrivilege} name nor {@code namespace:name}
     */
    public void setPrivilege(String id, boolean enabled) {
        if (!Privileges.isValidId(id)) {
            throw new IllegalArgumentException("Not a privilege ID: " + id);
        }
        this.privileges.put(id, enabled);
    }

    /**
     * A copy with only the privileges a client said it honours.
     *
     * @param declared the privileges list from the client's handshake response. Null (the client sent none) keeps
     *                 everything, which is what clients older than the list expect.
     */
    public ClientPrivilegesEvent restrictedTo(Collection<String> declared) {
        ClientPrivilegesEvent copy = new ClientPrivilegesEvent();
        for (Map.Entry<String, Boolean> entry : this.privileges.entrySet()) {
            if (declared == null || declared.contains(entry.getKey())) {
                copy.privileges.put(entry.getKey(), entry.getValue());
            }
        }
        return copy;
    }
}
