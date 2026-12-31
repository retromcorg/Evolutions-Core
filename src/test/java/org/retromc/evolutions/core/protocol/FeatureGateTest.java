package org.retromc.evolutions.core.protocol;

import org.junit.Test;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.events.v1.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class FeatureGateTest {

    private static final String BE = ClientTypes.BETA_EVOLUTIONS;
    private static final String OTHER = "SOME_OTHER_CLIENT";
    private static final List<String> NO_LIST = null;

    @Test
    public void sessionEventsGoToEveryClient() {
        for (String type : Arrays.asList(HandshakeInitiationEvent.TYPE, HandshakeResponseEvent.TYPE, DisconnectEvent.TYPE, ClientPrivilegesEvent.TYPE)) {
            assertTrue(type, FeatureGate.canSend(OTHER, null, Collections.<String>emptyList(), type, null, false));
            assertTrue(type, FeatureGate.canSend(OTHER, null, NO_LIST, type, null, false));
            assertTrue(type, FeatureGate.canSend(BE, "2.0.0", NO_LIST, type, null, false));
        }
    }

    @Test
    public void aFeatureListDecidesAndTheVersionIsIgnored() {
        List<String> features = Arrays.asList(Features.MOD_CHANNELS, Features.PLAYER_LIST);

        assertTrue(FeatureGate.canSend(OTHER, null, features, ModMessageEvent.TYPE, null, false));
        assertTrue(FeatureGate.canSend(OTHER, "not a version", features, PlayerListEvent.TYPE, null, false));
        assertFalse(FeatureGate.canSend(OTHER, null, features, PlayerTypingEvent.TYPE, null, true));

        // Listed, so sent even though the version is older than the feature
        assertTrue(FeatureGate.canSend(BE, "2.0.0", features, ModMessageEvent.TYPE, "2.0.9", false));
        // Not listed, so withheld even though the version is new enough
        assertFalse(FeatureGate.canSend(BE, "9.9.9", features, CookieStoreEvent.TYPE, "2.0.9", true));
        assertFalse(FeatureGate.canSend(BE, "9.9.9", Collections.<String>emptyList(), PlayerListEvent.TYPE, null, true));
    }

    @Test
    public void betaEvolutionsWithoutAListIsGatedByVersion() {
        assertTrue(FeatureGate.canSend(BE, "2.0.9", NO_LIST, ModMessageEvent.TYPE, null, false));
        assertTrue(FeatureGate.canSend(BE, "2.1.0-SNAPSHOT-abc123", NO_LIST, ModMessageEvent.TYPE, null, false));
        assertFalse(FeatureGate.canSend(BE, "2.0.8", NO_LIST, ModMessageEvent.TYPE, null, true));

        // Features without a legacy version go to every Beta Evolutions client
        assertTrue(FeatureGate.canSend(BE, "2.0.0", NO_LIST, PlayerListEvent.TYPE, null, false));
        assertTrue(FeatureGate.canSend(BE, "unknown", NO_LIST, PlayerListEvent.TYPE, null, false));

        // A version given by the caller wins over the feature's own
        assertFalse(FeatureGate.canSend(BE, "2.0.9", NO_LIST, ModMessageEvent.TYPE, "2.1.0", true));
        assertTrue(FeatureGate.canSend(BE, "2.0.0", NO_LIST, PlayerListEvent.TYPE, "2.0.0", false));
    }

    @Test
    public void anUncomparableVersionFollowsSendToUnknown() {
        assertTrue(FeatureGate.canSend(BE, "unknown", NO_LIST, PlayerTypingEvent.TYPE, null, true));
        assertFalse(FeatureGate.canSend(BE, "unknown", NO_LIST, PlayerTypingEvent.TYPE, null, false));
        assertTrue(FeatureGate.canSend(BE, null, NO_LIST, PlayerTypingEvent.TYPE, null, true));
    }

    @Test
    public void otherClientsWithoutAListGetNothingGated() {
        assertFalse(FeatureGate.canSend(OTHER, "2.1.0", NO_LIST, PlayerListEvent.TYPE, null, true));
        assertFalse(FeatureGate.canSend(null, "2.1.0", NO_LIST, PlayerListEvent.TYPE, null, true));
        assertFalse(FeatureGate.supports(OTHER, "2.1.0", NO_LIST, Features.PING));
    }

    @Test
    public void eventTypesNoFeatureCoversOnlyGoToBetaEvolutions() {
        String custom = "SOME_PLUGIN_EVENT";
        List<String> everything = Features.all();

        assertFalse(FeatureGate.canSend(OTHER, null, everything, custom, null, true));
        assertFalse(FeatureGate.canSend(OTHER, "2.1.0", everything, custom, "2.0.0", true));
        assertTrue(FeatureGate.canSend(BE, "2.1.0", everything, custom, null, false));
        assertTrue(FeatureGate.canSend(BE, "2.1.0", NO_LIST, custom, "2.0.6", false));
        assertFalse(FeatureGate.canSend(BE, "2.0.5", everything, custom, "2.0.6", true));
    }

    @Test
    public void supportsUsesTheListThenTheVersion() {
        assertTrue(FeatureGate.supports(OTHER, null, Collections.singletonList(Features.PING), Features.PING));
        assertFalse(FeatureGate.supports(BE, "9.9.9", Collections.<String>emptyList(), Features.PING));

        assertTrue(FeatureGate.supports(BE, "2.0.3", NO_LIST, Features.PING));
        assertFalse(FeatureGate.supports(BE, "2.0.2", NO_LIST, Features.PING));
        assertTrue(FeatureGate.supports(BE, "unknown", NO_LIST, Features.PING));
        assertTrue(FeatureGate.supports(BE, "2.0.0", NO_LIST, Features.VOIP));
    }

    @Test
    public void aPluginCanRegisterItsOwnFeature() {
        Features.register("testplugin:thing", "2.1.0", "testplugin:TEST_PLUGIN_EVENT");

        assertTrue(Features.isRegistered("testplugin:thing"));
        assertEquals("testplugin:thing", Features.forEventType("testplugin:TEST_PLUGIN_EVENT"));
        assertEquals("2.1.0", Features.legacyMinVersion("testplugin:thing"));
        assertTrue(Features.inNamespace("testplugin").contains("testplugin:thing"));
        assertTrue(FeatureGate.canSend(OTHER, null, Collections.singletonList("testplugin:thing"), "testplugin:TEST_PLUGIN_EVENT", null, false));
        assertFalse(FeatureGate.canSend(BE, "2.0.9", NO_LIST, "testplugin:TEST_PLUGIN_EVENT", null, true));

        // Registering it again adds event types
        Features.register("testplugin:thing", "2.1.0", "testplugin:TEST_PLUGIN_EVENT", "testplugin:TEST_PLUGIN_EVENT_2");
        assertEquals("testplugin:thing", Features.forEventType("testplugin:TEST_PLUGIN_EVENT_2"));
    }

    /** Released Beta Evolutions clients end the session over an unknown event type, so they must never get these. */
    @Test
    public void aFeatureWithoutALegacyVersionOnlyGoesToClientsThatListIt() {
        String feature = "testplugin:listed_only";
        String type = "testplugin:LISTED_ONLY";
        Features.register(feature, null, type);

        assertNull(Features.legacyMinVersion(feature));
        for (String version : new String[]{"2.0.0", "9.9.9", "unknown", null}) {
            assertFalse(version, FeatureGate.canSend(BE, version, NO_LIST, type, null, true));
            assertFalse(version, FeatureGate.supports(BE, version, NO_LIST, feature));
        }
        assertFalse(FeatureGate.canSend(BE, "9.9.9", Features.inNamespace(Features.NAMESPACE_CORE), type, null, true));
        assertTrue(FeatureGate.canSend(BE, "2.2.0", Collections.singletonList(feature), type, null, false));
        assertTrue(FeatureGate.canSend(OTHER, null, Collections.singletonList(feature), type, null, false));
    }

    @Test
    public void aPluginCannotTouchTheLibrarysFeatures() {
        for (String id : new String[]{Features.COOKIES, "core:new_thing", Features.QUESTS, "rmc:new_thing"}) {
            boolean before = Features.isRegistered(id);
            try {
                Features.register(id, null);
                fail(id + " was accepted from outside the library");
            } catch (IllegalArgumentException expected) {
                assertEquals(id, before, Features.isRegistered(id));
            }
        }
        assertEquals("2.0.9", Features.legacyMinVersion(Features.COOKIES));
        assertFalse(FeatureGate.canSend(BE, "2.0.5", NO_LIST, CookieStoreEvent.TYPE, null, false));
    }

    @Test
    public void aFeatureKeepsTheMinimumVersionItWasRegisteredWith() {
        Features.register("testplugin:fixed_version", null, "testplugin:FIXED_ONE");
        try {
            Features.register("testplugin:fixed_version", Features.ALL_VERSIONS, "testplugin:FIXED_TWO");
            fail("the minimum version was changed");
        } catch (IllegalArgumentException expected) {
            assertNull(Features.legacyMinVersion("testplugin:fixed_version"));
            assertNull(Features.forEventType("testplugin:FIXED_TWO"));
        }
        Features.register("testplugin:fixed_version", null, "testplugin:FIXED_TWO");
        assertEquals("testplugin:fixed_version", Features.forEventType("testplugin:FIXED_TWO"));
    }

    @Test
    public void aNamespacedTypeWithoutAFeatureGoesToNobody() {
        String type = "testplugin:NEVER_REGISTERED";
        assertFalse(FeatureGate.canSend(BE, "9.9.9", NO_LIST, type, null, true));
        assertFalse(FeatureGate.canSend(BE, "9.9.9", Features.all(), type, "2.0.0", true));
        assertFalse(FeatureGate.canSend(OTHER, null, Features.all(), type, null, true));
        assertFalse(FeatureGate.supports(BE, "9.9.9", NO_LIST, "testplugin:never_registered"));
    }

    @Test
    public void aPluginFeatureOnlyOwnsEventTypesInItsOwnNamespace() {
        for (String type : new String[]{"BARE_PLUGIN_EVENT", "otherplugin:THEIR_EVENT", "nsplugin:lowercase", PlayerListEvent.TYPE}) {
            try {
                Features.register("nsplugin:thing", null, "nsplugin:FINE", type);
                fail(type + " was accepted for a feature in another namespace");
            } catch (IllegalArgumentException expected) {
                assertNull(Features.forEventType(type.equals(PlayerListEvent.TYPE) ? "nsplugin:FINE" : type));
                assertFalse(Features.isRegistered("nsplugin:thing"));
            }
        }

        // This library's namespaces keep their bare type names
        assertTrue(Features.isLibraryNamespace(Features.NAMESPACE_CORE));
        assertFalse(Features.isLibraryNamespace(Features.NAMESPACE_BETAEVO));
        assertTrue(Features.isLibraryNamespace(Features.NAMESPACE_RMC));
        assertFalse(Features.isLibraryNamespace(Features.NAMESPACE_OXIDE));
        assertFalse(Features.isLibraryNamespace("nsplugin"));
        assertFalse(Features.isLibraryNamespace(null));
    }

    @Test
    public void theStandardHasOneNamespaceAndVendorsHaveTheirOwn() {
        // Everything the standard defines is core, whatever it is for
        for (String id : new String[]{Features.PLAYER_LIST, Features.VOIP, Features.PAINTING_SELECTOR, Features.CUSTOM_DISCS,
                Features.VANISH, Features.STAFF_TELEPORT, Features.QUICK_TELEPORT, Features.LOGBLOCK, Features.LMBD}) {
            assertEquals(id, Features.NAMESPACE_CORE, Features.namespaceOf(id));
        }
        assertEquals("core:staff_teleport", Features.STAFF_TELEPORT);
        assertEquals("2.0.1", Features.legacyMinVersion(Features.LMBD));

        // RetroMC's services are the one vendor namespace that ships here
        assertEquals(Arrays.asList(Features.VILLAGE, Features.ACHIEVEMENTS, Features.QUESTS), Features.inNamespace(Features.NAMESPACE_RMC));
        for (String id : Features.all()) {
            String namespace = Features.namespaceOf(id);
            if (!namespace.equals("testplugin")) {
                assertTrue(id, namespace.equals(Features.NAMESPACE_CORE) || namespace.equals(Features.NAMESPACE_RMC));
            }
        }
        assertTrue(Features.inNamespace(Features.NAMESPACE_BETAEVO).isEmpty());
    }

    @Test
    public void idsAreNamespacedAndLowercase() {
        assertTrue(Features.isValidId("core:player_list"));
        assertTrue(Features.isValidId("my-plugin:thing.v2"));
        // The name a complete rework of a feature would get
        assertTrue(Features.isValidId(Features.COOKIES + ".v2"));
        for (String bad : new String[]{null, "", "VOIP", "voip", "core:", ":voip", "core:voip:extra", "Core:voip", "core:player list"}) {
            assertFalse(String.valueOf(bad), Features.isValidId(bad));
            assertNull(String.valueOf(bad), Features.namespaceOf(bad));
        }
        assertEquals("core", Features.namespaceOf(Features.MOD_CHANNELS));
        assertEquals("rmc", Features.namespaceOf(Features.QUESTS));

        for (String id : Features.all()) {
            assertTrue(id, Features.isValidId(id));
        }
        assertTrue(Features.inNamespace(Features.NAMESPACE_CORE).contains(Features.MOD_CHANNELS));
        assertFalse(Features.inNamespace(Features.NAMESPACE_CORE).contains(Features.QUESTS));
    }

    @Test
    public void aBadRegistrationIsRejectedAndChangesNothing() {
        try {
            Features.register("NOT_NAMESPACED", null, "SOME_NEW_EVENT");
            fail("an ID without a namespace was accepted");
        } catch (IllegalArgumentException expected) {
            assertNull(Features.forEventType("SOME_NEW_EVENT"));
        }

        // An addon can't take an event that belongs to a built-in feature
        try {
            Features.register("testplugin:steal", null, "ANOTHER_NEW_EVENT", PlayerListEvent.TYPE);
            fail("an event type was taken from another feature");
        } catch (IllegalArgumentException expected) {
            assertEquals(Features.PLAYER_LIST, Features.forEventType(PlayerListEvent.TYPE));
            assertNull(Features.forEventType("ANOTHER_NEW_EVENT"));
            assertFalse(Features.isRegistered("testplugin:steal"));
        }
    }

    @Test
    public void lookupsOnUnknownNamesAreNull() {
        assertNull(Features.forEventType("NOT_A_REAL_EVENT"));
        assertNull(Features.forEventType(null));
        assertNull(Features.legacyMinVersion("NOT_A_REAL_FEATURE"));
        assertEquals(Features.ALL_VERSIONS, Features.legacyMinVersion(Features.PLAYER_LIST));
        assertFalse(Features.isRegistered(null));
    }

    /** A new event that nobody assigned to a feature would be sent to no third-party client, so catch it here. */
    @Test
    public void everyCoreEventIsInAFeatureOrAlwaysAllowed() {
        List<JsonEvent> events = Arrays.<JsonEvent>asList(
                new HandshakeInitiationEvent(), new HandshakeResponseEvent(), new DisconnectEvent(), new ClientPrivilegesEvent(),
                new PlayerListEvent(), new AchievementUnlockEvent(), new AchievementSyncEvent(), new AchievementRemoveEvent(),
                new SoundFromURLEvent(), new VoipOfferEvent(), new VoipPartyEvent(), new StaffTeleportEvent(),
                new VanishStateEvent(), new VillageChangeEvent(), new QuickPlayerTeleportEvent(), new LogBlockLookupResultEvent(),
                new PlayerSkinOverrideEvent(), new PlayerCapeOverrideEvent(), new CenterMessageEvent(), new PlayerTypingEvent(),
                new PaintingSelectEvent(), new CustomDiscsEvent(), new ModChannelsAvailableEvent(), new ModChannelRegisterEvent(),
                new ModChannelPeersEvent(), new ModMessageEvent(), new CookieStoreEvent(), new CookieRequestEvent(),
                new CookieResponseEvent(), new TransferEvent(), new QuestDataEvent(), new LMBDTokenEvent(), new LMBDBanEvent(),
                new WorldBorderEvent());

        // Same count as JsonEventRoundTripTest: adding an event class means adding it here too
        assertEquals(34, events.size());
        for (JsonEvent event : events) {
            String type = event.getType();
            assertTrue(type + " belongs to no feature", Features.isAlwaysAllowed(type) || Features.forEventType(type) != null);
        }
    }
}
