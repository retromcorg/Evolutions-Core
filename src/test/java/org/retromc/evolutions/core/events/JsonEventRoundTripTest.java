package org.retromc.evolutions.core.events;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;
import org.retromc.evolutions.core.events.v1.*;
import org.retromc.evolutions.core.privileges.ClientPrivilege;
import org.retromc.evolutions.core.protocol.ClientTypes;
import org.retromc.evolutions.core.protocol.Features;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class JsonEventRoundTripTest {

    private static final UUID UUID_A = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID UUID_B = UUID.fromString("66666666-7777-8888-9999-000000000000");

    /** One populated instance of every event type in the library. */
    private static List<JsonEvent> samples() {
        List<JsonEvent> events = new ArrayList<>();

        HandshakeInitiationEvent handshake = new HandshakeInitiationEvent("RetroMC", "2.3.0", "top", "bottom", "https://skins.example", "https://capes.example");
        handshake.pluginName = "ECC2";
        handshake.playerUuid = UUID_A;
        handshake.features = Arrays.asList(Features.PLAYER_LIST, Features.MOD_CHANNELS);
        events.add(handshake);
        HandshakeResponseEvent response = new HandshakeResponseEvent("2.1.0", "1.8.0_402", "amd64", "Windows 11", "hash", true);
        response.clientType = ClientTypes.BETA_EVOLUTIONS;
        response.clientVersion = "2.1.0";
        response.features = Arrays.asList(Features.PLAYER_LIST, Features.TYPING, Features.PING);
        events.add(response);
        events.add(new DisconnectEvent("bye"));

        Map<ClientPrivilege, Boolean> privileges = new EnumMap<>(ClientPrivilege.class);
        privileges.put(ClientPrivilege.FLY, true);
        privileges.put(ClientPrivilege.VOIP_DJ, true);
        privileges.put(ClientPrivilege.XRAY, false);
        events.add(new ClientPrivilegesEvent(privileges));

        events.add(new PlayerListEvent(new ArrayList<PlayerListEvent.PlayerEntry>()));
        events.add(new AchievementUnlockEvent("12", "icon"));
        events.add(new AchievementSyncEvent(Arrays.asList("1", "2")));
        events.add(new AchievementRemoveEvent("3"));
        events.add(SoundFromURLEvent.positionalMusic("https://example.com/a.ogg", 0.5F, 1.5F, 1.0, 64.0, -3.5, true));
        events.add(new VoipOfferEvent(UUID_A, "code", "127.0.0.1", 24454, 1));
        events.add(VoipOfferEvent.v3("127.0.0.1", 24454, new byte[16], 64000, 5000, 15000));
        events.add(new VoipPartyEvent(new ArrayList<VoipPartyEvent.PartyMember>()));
        events.add(new StaffTeleportEvent(1.5, 64.0, -2.5, 90.0F, 10.0F));
        events.add(new VanishStateEvent(true));
        events.add(new VillageChangeEvent());
        events.add(new QuickPlayerTeleportEvent("Notch", true));
        events.add(new LogBlockLookupResultEvent("lookup-1", "world", false, new ArrayList<LogBlockLookupResultEvent.Entry>(), 0));
        events.add(new PlayerSkinOverrideEvent("Notch", "https://example.com/skin.png"));
        events.add(new PlayerCapeOverrideEvent("Notch", "https://example.com/cape.png"));
        events.add(new CenterMessageEvent("hello", 2000L));
        events.add(new PlayerTypingEvent(true));
        events.add(new PlayerTypingEvent(Collections.singletonList(new PlayerTypingEvent.TypingPlayer("Notch", UUID_A.toString()))));
        events.add(new PaintingSelectEvent("Kebab"));
        events.add(new CustomDiscsEvent(new ArrayList<CustomDiscsEvent.Disc>()));

        events.add(new ModChannelsAvailableEvent(16, 4096));
        events.add(new ModChannelRegisterEvent(new ArrayList<ModChannelRegisterEvent.Channel>()));
        events.add(new ModChannelPeersEvent("mymod:main", new ArrayList<ModChannelPeersEvent.Peer>()));
        events.add(new ModMessageEvent());

        events.add(new CookieStoreEvent("mymod:session", "value", "HOST", "PERSISTENT", null, 1234567890L));
        events.add(new CookieRequestEvent(7, "mymod:session"));
        events.add(new CookieResponseEvent(7, "mymod:session", "value"));
        events.add(new TransferEvent("play.example.com", 25566));

        events.add(new WorldBorderEvent(Arrays.asList(
                WorldBorderEvent.Shape.circle(78.25, -361.5, 30000.0),
                WorldBorderEvent.Shape.rectangle(30368.0, 50528.0, -10592.0, 9568.0))));

        QuestDataEvent quests = new QuestDataEvent();
        quests.coins = 12;
        quests.dailyStreak = 3;
        quests.lastDailyCompletion = 99L;
        quests.last7Days = new boolean[]{true, false, true, false, false, false, true};
        QuestDataEvent.QuestEntry quest = new QuestDataEvent.QuestEntry();
        quest.id = "q1";
        quest.name = "Mine";
        quest.description = "Mine stone";
        quest.difficulty = "EASY";
        quest.questTypeName = "MINE";
        quest.category = "DAILY";
        quest.rewardCoins = 5;
        quest.progress = 5;
        quest.targetAmount = 10;
        quest.material = "STONE";
        quests.dailyQuests.add(quest);
        events.add(quests);

        events.add(new LMBDTokenEvent("token"));
        events.add(new LMBDBanEvent(UUID_A, "Target", UUID_B, "Admin", "griefing", 3600L, "1234"));

        return events;
    }

    @Test
    public void everyEventSurvivesEncodeDecodeEncode() {
        for (JsonEvent event : samples()) {
            String type = event.getType();
            String first = JsonEventRegistry.encode(event);

            JsonEvent decoded = JsonEventRegistry.decode(first);
            assertNotNull(type + " is not registered", decoded);
            assertEquals(type, event.getClass(), decoded.getClass());
            assertEquals(type, first, JsonEventRegistry.encode(decoded));
        }
    }

    @Test
    public void samplesCoverEveryEventClassOnce() {
        // 34 event classes; PlayerTypingEvent appears twice (one sample per direction), and so does
        // VoipOfferEvent (versions 1 and 3).
        // Adding an event class means adding a sample above and bumping this count.
        Set<Class<?>> classes = new HashSet<>();
        Set<String> types = new HashSet<>();
        for (JsonEvent event : samples()) {
            classes.add(event.getClass());
            types.add(event.getProtocol() + ":" + event.getType());
        }
        assertEquals(34, classes.size());
        assertEquals("two event classes share a type string", classes.size(), types.size());
    }

    @Test
    public void envelopeHasProtocolTypeAndData() {
        JsonObject root = JsonParser.parseString(JsonEventRegistry.encode(new TransferEvent("play.example.com", 25566))).getAsJsonObject();
        assertEquals(1, root.get("protocol").getAsInt());
        assertEquals("TRANSFER", root.get("type").getAsString());
        assertTrue(root.get("data").isJsonObject());
        assertEquals("play.example.com", root.getAsJsonObject("data").get("host").getAsString());
    }

    @Test
    public void unknownOrIncompleteEnvelopesDecodeToNull() {
        assertNull(JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"NOT_A_REAL_EVENT\",\"data\":{}}"));
        assertNull(JsonEventRegistry.decode("{\"protocol\":99,\"type\":\"TRANSFER\",\"data\":{}}"));
        assertNull(JsonEventRegistry.decode("{\"type\":\"TRANSFER\"}"));
        assertNull(JsonEventRegistry.decode(""));
    }

    @Test
    public void handshakeUuidIsSentAsAStringAndABadOneIsIgnored() {
        HandshakeInitiationEvent event = new HandshakeInitiationEvent("RetroMC", "2.3.0");
        event.playerUuid = UUID_A;
        String json = JsonEventRegistry.encode(event);
        assertTrue(json.contains("\"playerUuid\":\"" + UUID_A + "\""));

        HandshakeInitiationEvent bad = (HandshakeInitiationEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_INITIATION\",\"data\":{\"playerUuid\":\"nope\"}}");
        assertNotNull(bad);
        assertNull(bad.playerUuid);
    }

    @Test
    public void voipOfferVersion1IsUnchangedByVersion3() {
        assertEquals("{\"protocol\":1,\"type\":\"VOIP_OFFER\",\"data\":{\"sender\":\"" + UUID_A + "\",\"code\":\"code\","
                        + "\"voipIP\":\"127.0.0.1\",\"compatabilityVersion\":1,\"voipPort\":24454}}",
                JsonEventRegistry.encode(new VoipOfferEvent(UUID_A, "code", "127.0.0.1", 24454, 1)));
    }

    @Test
    public void voipOfferVersion3CarriesTheTokenAndLimits() {
        byte[] token = new byte[16];
        token[0] = 42;
        VoipOfferEvent offer = (VoipOfferEvent) JsonEventRegistry.decode(JsonEventRegistry.encode(
                VoipOfferEvent.v3("voice.example.com", 24454, token, 64000, 1000, 9000)));
        assertEquals(VoipOfferEvent.VERSION_UNIFIED, offer.getCompatabilityVersion());
        assertEquals("voice.example.com", offer.getVoipIP());
        assertEquals(24454, offer.getVoipPort());
        assertArrayEquals(token, offer.getToken());
        assertEquals(64000, offer.getMaxBitrate());
        assertEquals(1000, offer.getKeepaliveMs());
        assertEquals(9000, offer.getTimeoutMs());
        assertNull(offer.getCode());
        assertNull(offer.getSender());
    }

    @Test
    public void malformedVoipOfferFieldsReadAsMissing() {
        String[] numbers = {"null", "{}", "[]", "\"5\"", "true", "0", "-1", "1.5", "1e20"};
        String[] tokens = {"null", "{}", "[]", "\"\"", "7", "\"AAAA\"", "\"%%%\""};
        for (int i = 0; i < numbers.length; i++) {
            String number = numbers[i];
            VoipOfferEvent offer = (VoipOfferEvent) JsonEventRegistry.decode(
                    "{\"protocol\":1,\"type\":\"VOIP_OFFER\",\"data\":{\"compatabilityVersion\":3,\"token\":" + tokens[i % tokens.length]
                            + ",\"maxBitrate\":" + number + ",\"keepaliveMs\":" + number + ",\"timeoutMs\":" + number + "}}");
            assertNotNull(number, offer);
            assertNull(offer.getToken());
            assertEquals(number, 0, offer.getMaxBitrate());
            assertEquals(number, 5000, offer.getKeepaliveMs());
            assertEquals(number, 15000, offer.getTimeoutMs());
        }
    }

    @Test
    public void worldBorderKeepsShapesItCannotRead() {
        WorldBorderEvent decoded = (WorldBorderEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"WORLD_BORDER\",\"data\":{\"shapes\":["
                        + "{\"type\":\"circle\",\"x\":1.5,\"z\":-2.5,\"radius\":100.0},"
                        + "{\"type\":\"hexagon\",\"x\":0.0,\"z\":0.0},"
                        + "{\"type\":\"rectangle\",\"minX\":-8.0,\"maxX\":8.0,\"minZ\":-4.0},"
                        + "{\"type\":\"rectangle\",\"minX\":-8.0,\"maxX\":8.0,\"minZ\":-4.0,\"maxZ\":4.0}]}}");
        assertNotNull(decoded);
        assertEquals(4, decoded.shapes.size());
        assertEquals(WorldBorderEvent.Shape.CIRCLE, decoded.shapes.get(0).type);
        assertEquals(-2.5, decoded.shapes.get(0).z, 0.0);
        assertEquals(100.0, decoded.shapes.get(0).radius, 0.0);
        assertEquals("hexagon", decoded.shapes.get(1).type);
        assertEquals(WorldBorderEvent.Shape.RECTANGLE, decoded.shapes.get(2).type);
        assertTrue(Double.isNaN(decoded.shapes.get(2).maxZ));
        assertEquals(4.0, decoded.shapes.get(3).maxZ, 0.0);

        // the unreadable ones survive being sent on
        String again = JsonEventRegistry.encode(decoded);
        assertTrue(again, again.contains("{\"type\":\"hexagon\"}"));
        assertEquals(again, JsonEventRegistry.encode(JsonEventRegistry.decode(again)));

        WorldBorderEvent none = (WorldBorderEvent) JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"WORLD_BORDER\",\"data\":{}}");
        assertNotNull(none);
        assertTrue(none.shapes.isEmpty());
    }

    @Test
    public void aResponseFromAClientOlderThanClientTypesIsBetaEvolutions() {
        // What released clients send: no clientType, clientVersion or features
        HandshakeResponseEvent old = (HandshakeResponseEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{\"betaEvolutionsVersion\":\"2.0.9\",\"javaVersion\":\"1.8.0_402\","
                        + "\"architectingSystem\":\"amd64\",\"operatingSystem\":\"Windows 11\",\"clientHash\":\"hash\","
                        + "\"hardwareID\":[\"NOT_IMPLEMENTED\"],\"accepted\":true}}");
        assertNotNull(old);
        assertTrue(old.accepted);
        assertNull(old.clientType);
        assertNull(old.features);
        assertEquals(ClientTypes.BETA_EVOLUTIONS, old.getEffectiveClientType());
        assertEquals("2.0.9", old.getEffectiveClientVersion());
    }

    /** Core 1.0.x servers fail on a Beta Evolutions handshake without the hardwareID key, so it stays, empty. */
    @Test
    public void hardwareIdsAreNeverSentButOldServersStillGetTheKey() {
        JsonEvent old = JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{"
                + "\"betaEvolutionsVersion\":\"2.0.9\",\"hardwareID\":[\"secret\"],\"accepted\":true}}");
        assertEquals(new JsonArray(), old.toData().get("hardwareID"));

        HandshakeResponseEvent other = new HandshakeResponseEvent();
        other.clientType = "MY_CLIENT";
        assertFalse(other.toData().has("hardwareID"));
    }

    @Test
    public void playerListSaysWhichClientEachPlayerIsOn() {
        PlayerListEvent decoded = (PlayerListEvent) JsonEventRegistry.decode(JsonEventRegistry.encode(new PlayerListEvent(Arrays.asList(
                listed(true, ClientTypes.BETA_EVOLUTIONS), listed(true, "MY_CLIENT"), listed(false, null)))));

        assertListed(decoded.players.get(0), true, ClientTypes.BETA_EVOLUTIONS, true);
        assertListed(decoded.players.get(1), true, "MY_CLIENT", false);
        assertListed(decoded.players.get(2), false, null, false);

        // Released clients can't read an entry without the deprecated flag
        for (JsonElement player : decoded.toData().getAsJsonArray("players")) {
            assertTrue(player.getAsJsonObject().has("isBetaEvo"));
        }
    }

    @Test
    public void playerListWorksWithoutTheOldOrTheNewClientFields() {
        // An older server: isBetaEvo only
        assertListed(decodeListed("\"isBetaEvo\":true"), true, null, true);
        assertListed(decodeListed("\"isBetaEvo\":false"), false, null, false);
        // A server that dropped the deprecated flag
        assertListed(decodeListed("\"isEvo\":true,\"clientType\":\"BETA_EVOLUTIONS\""), true, ClientTypes.BETA_EVOLUTIONS, true);
        assertListed(decodeListed("\"isEvo\":true,\"clientType\":\"MY_CLIENT\""), true, "MY_CLIENT", false);
    }

    private static PlayerListEvent.PlayerEntry listed(boolean isEvo, String clientType) {
        return new PlayerListEvent.PlayerEntry(UUID_A, "Notch", null, null, null, null, null, isEvo, clientType, 42L, null, false, false);
    }

    private static PlayerListEvent.PlayerEntry decodeListed(String clientFields) {
        return ((PlayerListEvent) JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"PLAYER_LIST\",\"data\":{\"players\":[{"
                + "\"uuid\":\"" + UUID_A + "\",\"username\":\"Notch\",\"ping\":42," + clientFields + "}]}}")).players.get(0);
    }

    @SuppressWarnings("deprecation")
    private static void assertListed(PlayerListEvent.PlayerEntry entry, boolean isEvo, String clientType, boolean isBetaEvo) {
        assertEquals(isEvo, entry.isEvo);
        assertEquals(clientType, entry.clientType);
        assertEquals(isBetaEvo, entry.isBetaEvo);
    }

    @Test
    public void aResponseFromAnotherClientNeedsNoBetaEvolutionsFields() {
        HandshakeResponseEvent other = (HandshakeResponseEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{\"clientType\":\"MY_CLIENT\",\"clientVersion\":\"r12\","
                        + "\"features\":[\"core:mod_channels\"],\"accepted\":true}}");
        assertNotNull(other);
        assertTrue(other.accepted);
        assertNull(other.betaEvolutionsVersion);
        assertEquals("MY_CLIENT", other.getEffectiveClientType());
        assertEquals("r12", other.getEffectiveClientVersion());
        assertEquals(Collections.singletonList(Features.MOD_CHANNELS), other.features);

        // It survives being sent again without growing fields it never had
        assertFalse(JsonEventRegistry.encode(other).contains("betaEvolutionsVersion"));
    }

    @Test
    public void anEmptyFeatureListIsNotTheSameAsNone() {
        HandshakeResponseEvent none = new HandshakeResponseEvent("2.1.0", "17", "amd64", "Linux", "hash", true);
        none.features = new ArrayList<String>();
        HandshakeResponseEvent decoded = (HandshakeResponseEvent) JsonEventRegistry.decode(JsonEventRegistry.encode(none));
        assertNotNull(decoded.features);
        assertTrue(decoded.features.isEmpty());

        HandshakeResponseEvent empty = (HandshakeResponseEvent) JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{}}");
        assertNotNull(empty);
        assertFalse(empty.accepted);
        assertNull(empty.getEffectiveClientType());

        HandshakeInitiationEvent oldServer = (HandshakeInitiationEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_INITIATION\",\"data\":{\"serverName\":\"RetroMC\"}}");
        assertNull(oldServer.features);
        assertNull(oldServer.pluginName);
        assertFalse(JsonEventRegistry.encode(oldServer).contains("pluginName"));

        HandshakeInitiationEvent named = (HandshakeInitiationEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_INITIATION\",\"data\":{\"pluginName\":\"Hydra\",\"pluginVersion\":\"1.0\"}}");
        assertEquals("Hydra", named.pluginName);
        assertEquals("1.0", named.pluginVersion);
    }

    @Test
    public void theResponseListsThePrivilegesTheClientHonours() {
        HandshakeResponseEvent other = (HandshakeResponseEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{\"clientType\":\"MY_CLIENT\","
                        + "\"privileges\":[\"FLY\",\"myclient:minimap\"],\"accepted\":true}}");
        assertEquals(Arrays.asList("FLY", "myclient:minimap"), other.privileges);
        assertTrue(JsonEventRegistry.encode(other).contains("\"privileges\":[\"FLY\",\"myclient:minimap\"]"));

        // Released clients send no list, and that stays different from an empty one
        HandshakeResponseEvent old = (HandshakeResponseEvent) JsonEventRegistry.decode(
                "{\"protocol\":1,\"type\":\"HANDSHAKE_RESPONSE\",\"data\":{\"betaEvolutionsVersion\":\"2.0.9\",\"accepted\":true}}");
        assertNull(old.privileges);
        assertFalse(JsonEventRegistry.encode(old).contains("privileges"));
    }

    @Test
    public void privilegesKeepIdsThisLibraryDoesNotDefine() {
        String json = "{\"protocol\":1,\"type\":\"CLIENT_PRIVILEGES\",\"data\":{\"privileges\":{"
                + "\"FLY\":true,\"QUICK_MINE\":false,\"ADDED_IN_A_NEWER_VERSION\":true,\"myclient:minimap\":true,"
                + "\"not an id\":true,\"XRAY\":\"yes\",\"VANISH\":null}}}";
        ClientPrivilegesEvent decoded = (ClientPrivilegesEvent) JsonEventRegistry.decode(json);
        assertNotNull(decoded);

        // What a Beta Evolutions client reads is what it always read
        Map<ClientPrivilege, Boolean> known = new EnumMap<>(ClientPrivilege.class);
        known.put(ClientPrivilege.FLY, true);
        known.put(ClientPrivilege.QUICK_MINE, false);
        assertEquals(known, decoded.getPrivileges());

        // The rest is kept, apart from what isn't an ID or isn't true or false
        assertEquals(Arrays.asList("FLY", "QUICK_MINE", "ADDED_IN_A_NEWER_VERSION", "myclient:minimap"),
                new ArrayList<>(decoded.getAllById().keySet()));
        assertEquals("{\"protocol\":1,\"type\":\"CLIENT_PRIVILEGES\",\"data\":{\"privileges\":{"
                        + "\"FLY\":true,\"QUICK_MINE\":false,\"ADDED_IN_A_NEWER_VERSION\":true,\"myclient:minimap\":true}}}",
                JsonEventRegistry.encode(decoded));
    }

    @Test
    public void privilegesCanBeCutDownToWhatAClientDeclared() {
        ClientPrivilegesEvent event = new ClientPrivilegesEvent();
        event.setPrivilege(ClientPrivilege.FLY, true);
        event.setPrivilege(ClientPrivilege.XRAY, false);
        event.setPrivilege("myclient:minimap", true);

        assertEquals(Arrays.asList("FLY", "myclient:minimap"),
                new ArrayList<>(event.restrictedTo(Arrays.asList("myclient:minimap", "FLY", "myclient:other")).getAllById().keySet()));
        assertTrue(event.restrictedTo(Collections.<String>emptyList()).getAllById().isEmpty());
        // No list: a client older than the list gets everything, as before
        assertEquals(event.getAllById(), event.restrictedTo(null).getAllById());
        assertEquals(3, event.getAllById().size());

        try {
            event.setPrivilege("not an id", true);
            fail("a bad ID was accepted");
        } catch (IllegalArgumentException expected) {
            assertEquals(3, event.getAllById().size());
        }
    }

    @Test
    public void anEventWithTooManyPrivilegesIsCutOff() {
        StringBuilder json = new StringBuilder("{\"protocol\":1,\"type\":\"CLIENT_PRIVILEGES\",\"data\":{\"privileges\":{");
        for (int i = 0; i < ClientPrivilegesEvent.MAX_PRIVILEGES + 50; i++) {
            json.append(i == 0 ? "" : ",").append("\"flood:p").append(i).append("\":true");
        }
        ClientPrivilegesEvent decoded = (ClientPrivilegesEvent) JsonEventRegistry.decode(json.append("}}}").toString());
        assertEquals(ClientPrivilegesEvent.MAX_PRIVILEGES, decoded.getAllById().size());
    }

    @Test
    public void soundEventKeepsLocationAndOverrideFlag() {
        SoundFromURLEvent decoded = (SoundFromURLEvent) JsonEventRegistry.decode(
                JsonEventRegistry.encode(SoundFromURLEvent.positionalMusic("u", 1.0F, 1.0F, 1.0, 2.0, 3.0, true)));
        assertNotNull(decoded.location);
        assertEquals(2.0, decoded.location.y, 0.0);
        assertTrue(decoded.overrideCurrentMusic);
        assertEquals(SoundFromURLEvent.SoundType.MUSIC, decoded.soundType);
    }
}
