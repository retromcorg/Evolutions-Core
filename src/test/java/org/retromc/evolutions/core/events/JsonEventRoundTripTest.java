package org.retromc.evolutions.core.events;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;
import org.retromc.evolutions.core.events.v1.*;
import org.retromc.evolutions.core.privileges.ClientPrivilege;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class JsonEventRoundTripTest {

    private static final UUID UUID_A = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID UUID_B = UUID.fromString("66666666-7777-8888-9999-000000000000");

    /** One populated instance of every event type in the library. */
    private static List<JsonEvent> samples() {
        List<JsonEvent> events = new ArrayList<>();

        HandshakeInitiationEvent handshake = new HandshakeInitiationEvent("RetroMC", "2.3.0", "top", "bottom", "https://skins.example", "https://capes.example");
        handshake.playerUuid = UUID_A;
        events.add(handshake);
        events.add(new HandshakeResponseEvent("2.1.0", "1.8.0_402", "amd64", "Windows 11", Arrays.asList("hw1", "hw2"), "hash", true));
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
        events.add(new VoipOfferEvent(UUID_A, "code", "127.0.0.1", 24454, 3));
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
        // 34 event classes; PlayerTypingEvent appears twice (one sample per direction).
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
    public void soundEventKeepsLocationAndOverrideFlag() {
        SoundFromURLEvent decoded = (SoundFromURLEvent) JsonEventRegistry.decode(
                JsonEventRegistry.encode(SoundFromURLEvent.positionalMusic("u", 1.0F, 1.0F, 1.0, 2.0, 3.0, true)));
        assertNotNull(decoded.location);
        assertEquals(2.0, decoded.location.y, 0.0);
        assertTrue(decoded.overrideCurrentMusic);
        assertEquals(SoundFromURLEvent.SoundType.MUSIC, decoded.soundType);
    }
}
