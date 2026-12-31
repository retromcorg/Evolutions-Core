package org.retromc.evolutions.core.events;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.v1.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public final class JsonEventRegistry {

    private static final Gson GSON = new Gson();

    /**
     * Key: protocol + ":" + type
     * Value: JsonEvent subclass
     */
    private static final Map<String, Class<? extends JsonEvent>> EVENT_TYPES = new ConcurrentHashMap<>();

    /** Keys of the types this library registers itself. */
    private static final Set<String> BUILT_IN = new HashSet<>();

    /**
     * An event type defined outside this library: {@code namespace:NAME}, such as {@code myplugin:TRADE_OFFER}.
     * Types without a namespace are reserved for this library.
     */
    public static final Pattern TYPE_PATTERN = Pattern.compile("^[a-z0-9_.-]{1,32}:[A-Z0-9_]{1,64}$");

    private JsonEventRegistry() {
    }

    static {
        // Register built-in event types here

        // Handshake events
        builtIn(HandshakeInitiationEvent.TYPE, HandshakeInitiationEvent.class);
        builtIn(HandshakeResponseEvent.TYPE, HandshakeResponseEvent.class);


        builtIn(PlayerListEvent.TYPE, PlayerListEvent.class);
        builtIn(AchievementUnlockEvent.TYPE, AchievementUnlockEvent.class);
        builtIn(AchievementSyncEvent.TYPE, AchievementSyncEvent.class);
        builtIn(AchievementRemoveEvent.TYPE, AchievementRemoveEvent.class);
        builtIn(SoundFromURLEvent.TYPE, SoundFromURLEvent.class);
        builtIn(DisconnectEvent.TYPE, DisconnectEvent.class);
        builtIn(VoipOfferEvent.TYPE, VoipOfferEvent.class);
        builtIn(ClientPrivilegesEvent.TYPE, ClientPrivilegesEvent.class);
        builtIn(StaffTeleportEvent.TYPE, StaffTeleportEvent.class);
        builtIn(VanishStateEvent.TYPE, VanishStateEvent.class);
        builtIn(VillageChangeEvent.TYPE, VillageChangeEvent.class);
        builtIn(QuickPlayerTeleportEvent.TYPE, QuickPlayerTeleportEvent.class);
        builtIn(LogBlockLookupResultEvent.TYPE, LogBlockLookupResultEvent.class);
        builtIn(PlayerSkinOverrideEvent.TYPE, PlayerSkinOverrideEvent.class);
        builtIn(PlayerCapeOverrideEvent.TYPE, PlayerCapeOverrideEvent.class);
        builtIn(CenterMessageEvent.TYPE, CenterMessageEvent.class);
        builtIn(PlayerTypingEvent.TYPE, PlayerTypingEvent.class);
        builtIn(VoipPartyEvent.TYPE, VoipPartyEvent.class);
        builtIn(PaintingSelectEvent.TYPE, PaintingSelectEvent.class);
        builtIn(CustomDiscsEvent.TYPE, CustomDiscsEvent.class);
        builtIn(WorldBorderEvent.TYPE, WorldBorderEvent.class);

        // Mod channels (client to client mod messages relayed by the server)
        builtIn(ModChannelsAvailableEvent.TYPE, ModChannelsAvailableEvent.class);
        builtIn(ModChannelRegisterEvent.TYPE, ModChannelRegisterEvent.class);
        builtIn(ModChannelPeersEvent.TYPE, ModChannelPeersEvent.class);
        builtIn(ModMessageEvent.TYPE, ModMessageEvent.class);

        // Server cookies and server transfer
        builtIn(CookieStoreEvent.TYPE, CookieStoreEvent.class);
        builtIn(CookieRequestEvent.TYPE, CookieRequestEvent.class);
        builtIn(CookieResponseEvent.TYPE, CookieResponseEvent.class);
        builtIn(TransferEvent.TYPE, TransferEvent.class);

        // Plugin Events
        builtIn(QuestDataEvent.TYPE, QuestDataEvent.class);
        // Legacy Minecraft Ban Database events
        builtIn(LMBDTokenEvent.TYPE, LMBDTokenEvent.class);
        builtIn(LMBDBanEvent.TYPE, LMBDBanEvent.class);
    }

    private static void builtIn(String type, Class<? extends JsonEvent> clazz) {
        BUILT_IN.add(key(1, type));
        EVENT_TYPES.put(key(1, type), clazz);
    }

    /**
     * Register an event class for a type. A type defined outside this library is named {@code namespace:NAME}
     * ({@link #TYPE_PATTERN}), so two plugins can't pick the same one.
     * <p>
     * Registering one of this library's own types again replaces the class, so a plugin that ships its own class for
     * a built-in type (ECC2-RMC does for the achievement, VOIP and village events) keeps getting its own class back
     * from {@link #decode}. Any other type belongs to whoever registered it first.
     *
     * @throws IllegalStateException if the type isn't built in and a class with another name already has it.
     *                               The same class registered again (a plugin reload) is fine.
     */
    public static void registerEventType(int protocol, String type, Class<? extends JsonEvent> clazz) {
        String key = key(protocol, type);
        Class<? extends JsonEvent> existing = EVENT_TYPES.get(key);
        if (existing != null && !BUILT_IN.contains(key) && !existing.getName().equals(clazz.getName())) {
            throw new IllegalStateException("Event type " + type + " is already registered to " + existing.getName()
                    + ", so " + clazz.getName() + " can't take it. Name your own types namespace:NAME.");
        }
        EVENT_TYPES.put(key, clazz);
    }

    /** True for {@code namespace:NAME}, the form for types defined outside this library. */
    public static boolean isNamespacedType(String type) {
        return type != null && TYPE_PATTERN.matcher(type).matches();
    }

    /** The namespace of a {@code namespace:NAME} type, or null for one of this library's types or an invalid name. */
    public static String namespaceOfType(String type) {
        return isNamespacedType(type) ? type.substring(0, type.indexOf(':')) : null;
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
