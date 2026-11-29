package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.privileges.ClientPrivilege;

import java.util.EnumMap;
import java.util.Map;

/**
 * Event sent by the server to inform the client which privileges are enabled/disabled
 * for this player/session.
 */
public class ClientPrivilegesEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "CLIENT_PRIVILEGES";

    private final EnumMap<ClientPrivilege, Boolean> privileges =
            new EnumMap<>(ClientPrivilege.class);

    public ClientPrivilegesEvent() {
    }

    public ClientPrivilegesEvent(Map<ClientPrivilege, Boolean> privileges) {
        if (privileges != null) {
            this.privileges.putAll(privileges);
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

        for (Map.Entry<ClientPrivilege, Boolean> entry : this.privileges.entrySet()) {
            privsObj.addProperty(entry.getKey().name(), entry.getValue());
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

        JsonObject privsObj = data.getAsJsonObject("privileges");

        for (ClientPrivilege p : ClientPrivilege.values()) {
            if (privsObj.has(p.name())) {
                boolean enabled = privsObj.get(p.name()).getAsBoolean();
                this.privileges.put(p, enabled);
            }
        }
    }

    public Map<ClientPrivilege, Boolean> getPrivileges() {
        return new EnumMap<>(privileges);
    }

    public void setPrivilege(ClientPrivilege privilege, boolean enabled) {
        this.privileges.put(privilege, enabled);
    }
}
