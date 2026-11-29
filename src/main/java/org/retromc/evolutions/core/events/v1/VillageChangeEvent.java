package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.UUID;

public class VillageChangeEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "VILLAGE_CHANGE";

    public ZoneType zoneType;
    public String zoneName;

    // Only relevant if zone == VILLAGE
    public UUID villageUUID;
    public Boolean isMember;

    public VillageChangeEvent() {
    }

    public static VillageChangeEvent wilderness() {
        return region("wilderness");
    }

    public static VillageChangeEvent region(
            String regionName
    ) {
        VillageChangeEvent e = new VillageChangeEvent();
        e.zoneType = ZoneType.REGION;
        e.zoneName = regionName;
        return e;
    }

    public static VillageChangeEvent village(
            UUID villageUUID,
            String zoneName,
            boolean isMember
    ) {
        VillageChangeEvent e = new VillageChangeEvent();
        e.zoneType = ZoneType.VILLAGE;
        e.villageUUID = villageUUID;
        e.zoneName = zoneName;
        e.isMember = isMember;
        return e;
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

        if (zoneType != null) {
            data.addProperty("zoneType", zoneType.name());
            data.addProperty("zoneName", zoneName);
        }

        if (zoneType == ZoneType.VILLAGE) {
            if (villageUUID != null) data.addProperty("villageID", villageUUID.toString());
            if (isMember != null) data.addProperty("isMember", isMember);
        }

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        zoneType = null;
        zoneName = null;
        if (data.has("zoneType") && !data.get("zoneType").isJsonNull()) {
            try {
                zoneType = ZoneType.valueOf(data.get("zoneType").getAsString());
            }
            catch (IllegalArgumentException ignored) {
            }
        }

        if (data.has("zoneName") && !data.get("zoneName").isJsonNull())
            zoneName = data.get("zoneName").getAsString();

        // Reset optional fields
        villageUUID = null;
        isMember = null;

        if (zoneType == ZoneType.VILLAGE) {
            if (data.has("villageID") && !data.get("villageID").isJsonNull())
                villageUUID = UUID.fromString(data.get("villageID").getAsString());

            if (data.has("isMember") && !data.get("isMember").isJsonNull())
                isMember = data.get("isMember").getAsBoolean();
        }
    }

    public boolean isRegion() {
        return zoneType == ZoneType.REGION;
    }

    public boolean isVillage() {
        return zoneType == ZoneType.VILLAGE;
    }

    public enum ZoneType {
        REGION,
        VILLAGE,
    }

}
