package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VoipPartyEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "VOIP_PARTY_UPDATE";

    private List<PartyMember> members;

    public VoipPartyEvent() {
        this.members = new ArrayList<>();
    }

    public VoipPartyEvent(List<PartyMember> members) {
        this.members = members != null ? members : new ArrayList<>();
    }

    @Override public int getProtocol() { return PROTOCOL; }
    @Override public String getType()   { return TYPE; }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        JsonArray arr = new JsonArray();
        for (PartyMember m : members) {
            JsonObject mo = new JsonObject();
            mo.addProperty("uuid", m.uuid.toString());
            mo.addProperty("username", m.username);
            arr.add(mo);
        }
        data.add("members", arr);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        members = new ArrayList<>();
        if (!data.has("members") || !data.get("members").isJsonArray()) return;
        for (JsonElement el : data.getAsJsonArray("members")) {
            if (!el.isJsonObject()) continue;
            JsonObject mo = el.getAsJsonObject();
            try {
                UUID uuid = UUID.fromString(mo.get("uuid").getAsString());
                String username = mo.has("username") ? mo.get("username").getAsString() : "";
                members.add(new PartyMember(uuid, username));
            } catch (Exception ignored) {}
        }
    }

    public List<PartyMember> getMembers() { return members; }

    public static class PartyMember {
        public final UUID uuid;
        public final String username;

        public PartyMember(UUID uuid, String username) {
            this.uuid = uuid;
            this.username = username;
        }
    }
}
