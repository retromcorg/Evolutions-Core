package org.retromc.evolutions.core.events;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.v1.*;

import java.util.HashMap;
import java.util.Map;

public final class JsonEventRegistry {

    private static final Gson GSON = new Gson();

    /**
     * Key: protocol + ":" + type
     * Value: JsonEvent subclass
     */
    private static final Map<String, Class<? extends JsonEvent>> EVENT_TYPES = new HashMap<>();

    private JsonEventRegistry() {
    }

    static {
        // Register built-in event types here

        // Handshake events
        registerEventType(1, HandshakeInitiationEvent.TYPE, HandshakeInitiationEvent.class);
        registerEventType(1, HandshakeResponseEvent.TYPE, HandshakeResponseEvent.class);


        registerEventType(1, PlayerListEvent.TYPE, PlayerListEvent.class);
        registerEventType(1, AchievementUnlockEvent.TYPE, AchievementUnlockEvent.class);
        registerEventType(1, AchievementSyncEvent.TYPE, AchievementSyncEvent.class);
        registerEventType(1, AchievementRemoveEvent.TYPE, AchievementRemoveEvent.class);
        registerEventType(1, SoundFromURLEvent.TYPE, SoundFromURLEvent.class);
        registerEventType(1, DisconnectEvent.TYPE, DisconnectEvent.class);
        registerEventType(1, VoipOfferEvent.TYPE, VoipOfferEvent.class);
        registerEventType(1, ClientPrivilegesEvent.TYPE, ClientPrivilegesEvent.class);
        registerEventType(1, StaffTeleportEvent.TYPE, StaffTeleportEvent.class);
        registerEventType(1, VanishStateEvent.TYPE, VanishStateEvent.class);
        registerEventType(1, VillageChangeEvent.TYPE, VillageChangeEvent.class);
        registerEventType(1, QuickPlayerTeleportEvent.TYPE, QuickPlayerTeleportEvent.class);
        registerEventType(1, LogBlockLookupResultEvent.TYPE, LogBlockLookupResultEvent.class);
        registerEventType(1, PlayerSkinOverrideEvent.TYPE, PlayerSkinOverrideEvent.class);
        registerEventType(1, PlayerCapeOverrideEvent.TYPE, PlayerCapeOverrideEvent.class);
        registerEventType(1, CenterMessageEvent.TYPE, CenterMessageEvent.class);
        registerEventType(1, PlayerTypingEvent.TYPE, PlayerTypingEvent.class);
        registerEventType(1, VoipPartyEvent.TYPE, VoipPartyEvent.class);
        registerEventType(1, PaintingSelectEvent.TYPE, PaintingSelectEvent.class);
        registerEventType(1, CustomDiscsEvent.TYPE, CustomDiscsEvent.class);
        registerEventType(1, WorldBorderEvent.TYPE, WorldBorderEvent.class);

        // Mod channels (client to client mod messages relayed by the server)
        registerEventType(1, ModChannelsAvailableEvent.TYPE, ModChannelsAvailableEvent.class);
        registerEventType(1, ModChannelRegisterEvent.TYPE, ModChannelRegisterEvent.class);
        registerEventType(1, ModChannelPeersEvent.TYPE, ModChannelPeersEvent.class);
        registerEventType(1, ModMessageEvent.TYPE, ModMessageEvent.class);

        // Server cookies and server transfer
        registerEventType(1, CookieStoreEvent.TYPE, CookieStoreEvent.class);
        registerEventType(1, CookieRequestEvent.TYPE, CookieRequestEvent.class);
        registerEventType(1, CookieResponseEvent.TYPE, CookieResponseEvent.class);
        registerEventType(1, TransferEvent.TYPE, TransferEvent.class);

        // Plugin Events
        registerEventType(1, QuestDataEvent.TYPE, QuestDataEvent.class);
        // Legacy Minecraft Ban Database events
        registerEventType(1, LMBDTokenEvent.TYPE, LMBDTokenEvent.class);
        registerEventType(1, LMBDBanEvent.TYPE, LMBDBanEvent.class);
    }

    /**
     * Register an event class for a type. Registering a type again replaces the earlier class, so a plugin that
     * ships its own class for a built-in type (ECC2-RMC does for the achievement, VOIP and village events) keeps
     * getting its own class back from {@link #decode}.
     */
    public static void registerEventType(int protocol, String type, Class<? extends JsonEvent> clazz) {
        EVENT_TYPES.put(key(protocol, type), clazz);
    }

    private static String key(int protocol, String type) {
        return protocol + ":" + type;
    }

    /**
     * Encode a JsonEvent into a JSON string:
     * <p>
     * {
     * "protocol": 1,
     * "type": "HANDSHAKE_INITIATION",
     * "data": { ... }
     * }
     */
    public static String encode(JsonEvent event) {
        JsonObject root = new JsonObject();
        root.addProperty("protocol", event.getProtocol());
        root.addProperty("type", event.getType());
        root.add("data", event.toData());
        return GSON.toJson(root);
    }

    /**
     * Decode a JSON string into a JsonEvent instance.
     * Returns null on missing/unknown type.
     */
    public static JsonEvent decode(String json) {
        JsonObject root = GSON.fromJson(json, JsonObject.class);
        if (root == null) {
            return null;
        }

        Integer protocol = root.has("protocol") ? root.get("protocol").getAsInt() : null;
        String type = root.has("type") ? root.get("type").getAsString() : null;
        JsonObject data = root.has("data") && root.get("data").isJsonObject()
                ? root.getAsJsonObject("data")
                : new JsonObject();

        if (protocol == null || type == null) {
            return null;
        }

        Class<? extends JsonEvent> clazz = EVENT_TYPES.get(key(protocol, type));
        if (clazz == null) {
            // Unknown event type
            return null;
        }

        try {
            JsonEvent event = clazz.getDeclaredConstructor().newInstance();
            event.fromData(data);
            return event;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
