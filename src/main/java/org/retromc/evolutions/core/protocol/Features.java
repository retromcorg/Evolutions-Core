package org.retromc.evolutions.core.protocol;

import org.retromc.evolutions.core.events.JsonEventRegistry;
import org.retromc.evolutions.core.events.v1.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Named protocol features. A client lists the ones it implements in its handshake response and the server only
 * sends it events that belong to those. The server lists the ones it has enabled in its handshake initiation.
 * <p>
 * Each feature also records the first Beta Evolutions version that had it, which is how the server gates clients
 * that predate feature lists.
 * <p>
 * An ID is {@code namespace:name}, and there are two kinds of namespace. {@code core} holds every feature the
 * standard defines, with no further grouping: what a feature is for (a staff tool, a tab list) is documentation, not
 * part of its ID. Every other namespace belongs to a vendor, a client, server or plugin that defines features of its
 * own ({@code myplugin:thing}), and only says who defined the wire format, not who may implement it. {@code rmc} is
 * RetroMC's, whose features ship with this library. {@code betaevo}, {@code oxide} and {@code bmc} are reserved for
 * those projects. A client can list any valid ID in its handshake whether or not it is registered here. A plugin
 * that sends its own events registers them with {@link #register} so they are only sent to clients that list the
 * feature.
 * <p>
 * A feature changes by adding optional fields. If one ever needs a complete rework that existing implementations
 * can't ignore, the rework is a new feature with a {@code .v2} suffix ({@code core:cookies.v2}) and new event types,
 * and the old feature stays as it is. The protocol number never changes.
 */
public final class Features {

    /** Every feature the standard defines. Reserved for this library. */
    public static final String NAMESPACE_CORE = "core";
    /** RetroMC's vendor namespace, for its own services. Its features ship with this library, so it is reserved too. */
    public static final String NAMESPACE_RMC = "rmc";
    /** Reserved for the Beta Evolutions client, for features it defines outside the standard. None exist yet. */
    public static final String NAMESPACE_BETAEVO = "betaevo";
    /** Reserved for the Oxide client, developed by Old School Minecraft. Its features are defined there, not here. */
    public static final String NAMESPACE_OXIDE = "oxide";
    /** Reserved for BetaMC. Its features are defined there, not here. */
    public static final String NAMESPACE_BMC = "bmc";

    /** A feature ID: {@code namespace:name}, lowercase. */
    public static final Pattern ID_PATTERN = Pattern.compile("^[a-z0-9_.-]{1,32}:[a-z0-9_.-]{1,32}$");

    /** A legacy minimum version meaning every Beta Evolutions 2 release handles the feature's events. */
    public static final String ALL_VERSIONS = "*";

    public static final String PLAYER_LIST = "core:player_list";
    public static final String SOUND_FROM_URL = "core:sound_from_url";
    public static final String CENTER_MESSAGE = "core:center_message";
    /** Packet 222 ping. Has no JSON events. */
    public static final String PING = "core:ping";
    public static final String TYPING = "core:typing";
    public static final String COOKIES = "core:cookies";
    public static final String TRANSFER = "core:transfer";
    /** Experimental: the mod channel events may still change in ways the other features are not allowed to. */
    public static final String MOD_CHANNELS = "core:mod_channels";
    public static final String SKIN_OVERRIDE = "core:skin_override";
    public static final String WORLD_BORDER = "core:world_border";
    public static final String VOIP = "core:voip";
    public static final String PAINTING_SELECTOR = "core:painting_selector";

    public static final String CUSTOM_DISCS = "core:custom_discs";
    public static final String VANISH = "core:vanish";
    public static final String STAFF_TELEPORT = "core:staff_teleport";
    public static final String QUICK_TELEPORT = "core:quick_teleport";
    public static final String LOGBLOCK = "core:logblock";
    public static final String LMBD = "core:lmbd";

    public static final String ACHIEVEMENTS = "rmc:achievements";
    public static final String QUESTS = "rmc:quests";
    public static final String VILLAGE = "rmc:village";

    /** Feature ID to legacy minimum version. An empty string means no client without a feature list has it. */
    private static final Map<String, String> LEGACY_MIN_VERSIONS = Collections.synchronizedMap(new LinkedHashMap<String, String>());
    private static final Map<String, String> FEATURE_BY_EVENT_TYPE = new ConcurrentHashMap<String, String>();
    private static final Set<String> ALWAYS_ALLOWED = new HashSet<String>();

    private Features() {
    }

    static {
        // Needed to set up and end a session, so they belong to no feature and are never gated
        ALWAYS_ALLOWED.add(HandshakeInitiationEvent.TYPE);
        ALWAYS_ALLOWED.add(HandshakeResponseEvent.TYPE);
        ALWAYS_ALLOWED.add(DisconnectEvent.TYPE);
        ALWAYS_ALLOWED.add(ClientPrivilegesEvent.TYPE);

        // In every Beta Evolutions 2 release, or never version gated
        add(PLAYER_LIST, ALL_VERSIONS, PlayerListEvent.TYPE);
        add(SOUND_FROM_URL, ALL_VERSIONS, SoundFromURLEvent.TYPE);
        add(CUSTOM_DISCS, ALL_VERSIONS, CustomDiscsEvent.TYPE);
        add(VOIP, ALL_VERSIONS, VoipOfferEvent.TYPE, VoipPartyEvent.TYPE);
        add(STAFF_TELEPORT, ALL_VERSIONS, StaffTeleportEvent.TYPE);
        add(VANISH, ALL_VERSIONS, VanishStateEvent.TYPE);
        add(VILLAGE, ALL_VERSIONS, VillageChangeEvent.TYPE);
        add(QUICK_TELEPORT, ALL_VERSIONS, QuickPlayerTeleportEvent.TYPE);
        add(LOGBLOCK, ALL_VERSIONS, LogBlockLookupResultEvent.TYPE);
        add(SKIN_OVERRIDE, ALL_VERSIONS, PlayerSkinOverrideEvent.TYPE, PlayerCapeOverrideEvent.TYPE);
        add(PAINTING_SELECTOR, ALL_VERSIONS, PaintingSelectEvent.TYPE);

        add(LMBD, "2.0.1", LMBDTokenEvent.TYPE, LMBDBanEvent.TYPE);
        add(CENTER_MESSAGE, "2.0.3", CenterMessageEvent.TYPE);
        add(PING, "2.0.3");
        add(TYPING, "2.0.5", PlayerTypingEvent.TYPE);
        add(ACHIEVEMENTS, "2.0.6", AchievementUnlockEvent.TYPE, AchievementSyncEvent.TYPE, AchievementRemoveEvent.TYPE);
        add(QUESTS, "2.0.7", QuestDataEvent.TYPE);
        add(COOKIES, "2.0.9", CookieStoreEvent.TYPE, CookieRequestEvent.TYPE, CookieResponseEvent.TYPE);
        add(TRANSFER, "2.0.9", TransferEvent.TYPE);
        add(MOD_CHANNELS, "2.0.9",
                ModChannelsAvailableEvent.TYPE, ModChannelRegisterEvent.TYPE, ModChannelPeersEvent.TYPE, ModMessageEvent.TYPE);
        add(WORLD_BORDER, "2.1.1", WorldBorderEvent.TYPE);
    }

    /**
     * Register a feature of your own, or add event types to one you registered before.
     *
     * @param id               the {@code namespace:name} clients and servers list in the handshake, in a namespace
     *                         this library doesn't reserve. Never change one once released.
     * @param legacyMinVersion the first Beta Evolutions version that understands the feature's events, for clients
     *                         that send no feature list. Null if those clients must never be sent them, which is
     *                         right for any feature defined outside this library. {@link #ALL_VERSIONS} if every
     *                         one of them handles the events.
     * @param eventTypes       the {@code TYPE} strings of the events that belong to the feature, all in the same namespace
     *                         ({@code myplugin:trading} owns {@code myplugin:TRADE_OFFER}).
     * @throws IllegalArgumentException if the ID isn't {@code namespace:name} or is in one of this library's
     *                                  namespaces, the feature is already registered with another minimum version,
     *                                  an event type already belongs to another feature, or an event type isn't in
     *                                  the feature's namespace
     */
    public static void register(String id, String legacyMinVersion, String... eventTypes) {
        if (!isValidId(id)) {
            throw new IllegalArgumentException("Feature ID must be namespace:name in lowercase, got: " + id);
        }
        String namespace = namespaceOf(id);
        if (isLibraryNamespace(namespace)) {
            throw new IllegalArgumentException("Namespace " + namespace + " is reserved, got: " + id);
        }
        for (String eventType : eventTypes) {
            if (!namespace.equals(JsonEventRegistry.namespaceOfType(eventType))) {
                throw new IllegalArgumentException("Feature " + id + " can only own event types named " + namespace
                        + ":NAME, got: " + eventType);
            }
        }
        add(id, legacyMinVersion, eventTypes);
    }

    private static synchronized void add(String id, String legacyMinVersion, String... eventTypes) {
        // Check everything before changing anything, so a rejected call registers nothing
        String minVersion = legacyMinVersion == null ? "" : legacyMinVersion;
        String existing = LEGACY_MIN_VERSIONS.get(id);
        if (existing != null && !existing.equals(minVersion)) {
            throw new IllegalArgumentException("Feature " + id + " is already registered with minimum version "
                    + (existing.isEmpty() ? "null" : existing));
        }
        for (String eventType : eventTypes) {
            String owner = FEATURE_BY_EVENT_TYPE.get(eventType);
            if (owner != null && !owner.equals(id)) {
                throw new IllegalArgumentException("Event type " + eventType + " already belongs to feature " + owner);
            }
        }
        LEGACY_MIN_VERSIONS.put(id, minVersion);
        for (String eventType : eventTypes) {
            FEATURE_BY_EVENT_TYPE.put(eventType, id);
        }
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }

    /** True for the namespaces only this library defines features, privileges and event types in. */
    public static boolean isLibraryNamespace(String namespace) {
        return NAMESPACE_CORE.equals(namespace) || NAMESPACE_RMC.equals(namespace);
    }

    /** The part of an ID before the colon, or null if the ID isn't valid. */
    public static String namespaceOf(String id) {
        return isValidId(id) ? id.substring(0, id.indexOf(':')) : null;
    }

    /** Every registered feature ID in a namespace, in registration order. */
    public static List<String> inNamespace(String namespace) {
        List<String> ids = new ArrayList<String>();
        for (String id : all()) {
            if (id.startsWith(namespace + ":")) {
                ids.add(id);
            }
        }
        return ids;
    }

    public static boolean isRegistered(String id) {
        return id != null && LEGACY_MIN_VERSIONS.containsKey(id);
    }

    /** The feature an event type belongs to, or null if it belongs to none. */
    public static String forEventType(String eventType) {
        return eventType == null ? null : FEATURE_BY_EVENT_TYPE.get(eventType);
    }

    /** True for the handshake, disconnect and privilege events, which every client must handle. */
    public static boolean isAlwaysAllowed(String eventType) {
        return ALWAYS_ALLOWED.contains(eventType);
    }

    /**
     * The first Beta Evolutions version with this feature, or {@link #ALL_VERSIONS}. Null if only clients that list
     * the feature have it, or if it isn't registered.
     */
    public static String legacyMinVersion(String id) {
        String version = id == null ? null : LEGACY_MIN_VERSIONS.get(id);
        return version == null || version.isEmpty() ? null : version;
    }

    /** Every registered feature ID, in registration order. */
    public static List<String> all() {
        synchronized (LEGACY_MIN_VERSIONS) {
            return new ArrayList<String>(LEGACY_MIN_VERSIONS.keySet());
        }
    }
}
