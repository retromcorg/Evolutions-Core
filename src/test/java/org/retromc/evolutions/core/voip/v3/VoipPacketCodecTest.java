package org.retromc.evolutions.core.voip.v3;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

import static org.junit.Assert.*;

public class VoipPacketCodecTest {

    private static final byte[] TOKEN = hex("000102030405060708090a0b0c0d0e0f");
    private static final byte[] OTHER_TOKEN = hex("101112131415161718191a1b1c1d1e1f");
    private static final UUID SPEAKER = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final byte[] FRAME = hex("480102");

    // These are also in docs/voip.md, for implementations in other languages
    private static final String HEADER = "000102030405060708090a0b0c0d0e0f";
    private static final String HELLO = "be030100" + HEADER;
    private static final String HELLO_ACK = "be030200" + HEADER;
    private static final String PING = "be030300" + HEADER + "0102030405060708";
    private static final String PONG = "be030400" + HEADER + "0102030405060708";
    private static final String BYE = "be030500" + HEADER + "01";
    private static final String VOICE_UP = "be031000" + HEADER + "0000000000000001000003c0480102";
    private static final String VOICE_UP_EXTENSION = "be031000" + HEADER + "01000104ffffffff000007808002aabb480102";
    private static final String VOICE_UP_END = "be031000" + HEADER + "000001000000000200000780";
    private static final String VOICE_POSITIONAL = "be031000" + HEADER + "0000000000000001000003c0"
            + "11111111222233334444555555555555" + "00000080" + "0000003000000800ffffffb0" + "480102";
    private static final String VOICE_DIRECT = "be031000" + HEADER + "0000000000000001000003c0"
            + "11111111222233334444555555555555" + "01010000" + "000000000000000000000000" + "480102";

    private static final String[] FROM_CLIENT = {HELLO, PING, PONG, BYE, VOICE_UP, VOICE_UP_EXTENSION, VOICE_UP_END};
    private static final String[] FROM_RELAY = {HELLO_ACK, PING, PONG, BYE, VOICE_POSITIONAL, VOICE_DIRECT};

    private static byte[] hex(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) {
            out.append(String.format("%02x", b & 0xFF));
        }
        return out.toString();
    }

    private static VoipPayload up(byte[] packet) {
        return VoipPacketCodec.decodeFromClient(packet, 0, packet.length);
    }

    private static VoipPayload down(byte[] packet) {
        return VoipPacketCodec.decodeFromRelay(packet, 0, packet.length, TOKEN);
    }

    private static VoipVoiceUp voice() {
        return VoipVoiceUp.opus(VoipProtocol.STREAM_MICROPHONE, 1, 960, false, FRAME);
    }

    private static void rejected(Runnable action) {
        try {
            action.run();
        }
        catch (IllegalArgumentException expected) {
            return;
        }
        fail("accepted");
    }

    @Test
    public void encodesTheDocumentedBytes() {
        assertEquals(HELLO, hex(VoipPacketCodec.encode(TOKEN, VoipControl.hello(null))));
        assertEquals(HELLO_ACK, hex(VoipPacketCodec.encode(TOKEN, VoipControl.helloAck(VoipExtensions.NONE))));
        assertEquals(PING, hex(VoipPacketCodec.encode(TOKEN, VoipControl.ping(0x0102030405060708L))));
        assertEquals(PONG, hex(VoipPacketCodec.encode(TOKEN, VoipControl.pong(0x0102030405060708L))));
        assertEquals(BYE, hex(VoipPacketCodec.encode(TOKEN, VoipControl.bye(VoipProtocol.BYE_LEAVING))));
        assertEquals(VOICE_UP, hex(VoipPacketCodec.encode(TOKEN, voice())));
        assertEquals(VOICE_UP_EXTENSION, hex(VoipPacketCodec.encode(TOKEN, new VoipVoiceUp(VoipProtocol.STREAM_MUSIC,
                VoipProtocol.CODEC_OPUS, VoipProtocol.VOICE_FLAG_END, 0xFFFFFFFFL, 1920,
                VoipExtensions.NONE.with(128, hex("aabb")), FRAME))));
        assertEquals(VOICE_UP_END, hex(VoipPacketCodec.encode(TOKEN, VoipVoiceUp.opus(0, 2, 1920, true, new byte[0]))));
        assertEquals(VOICE_POSITIONAL, hex(VoipPacketCodec.encode(TOKEN,
                VoipVoiceDown.positional(voice(), SPEAKER, VoipProtocol.CATEGORY_PROXIMITY, 128, 1.5, 64, -2.5))));
        assertEquals(VOICE_DIRECT, hex(VoipPacketCodec.encode(TOKEN,
                VoipVoiceDown.direct(voice(), SPEAKER, VoipProtocol.CATEGORY_PARTY))));
    }

    @Test
    public void theDocumentationHasTheSameBytes() throws IOException {
        String doc = new String(Files.readAllBytes(Paths.get("docs", "voip.md")), StandardCharsets.UTF_8).replaceAll("\\s", "");
        for (String[] vectors : new String[][]{FROM_CLIENT, FROM_RELAY}) {
            for (String vector : vectors) {
                assertTrue(vector, doc.contains(vector));
            }
        }
    }

    @Test
    public void decodingThenEncodingGivesTheSameBytes() {
        for (String vector : FROM_CLIENT) {
            assertEquals(vector, hex(VoipPacketCodec.encode(TOKEN, up(hex(vector)))));
        }
        for (String vector : FROM_RELAY) {
            assertEquals(vector, hex(VoipPacketCodec.encode(TOKEN, down(hex(vector)))));
        }
    }

    @Test
    public void voiceFieldsAreRead() {
        VoipVoiceUp up = (VoipVoiceUp) up(hex(VOICE_UP_EXTENSION));
        assertEquals(VoipProtocol.STREAM_MUSIC, up.getStream());
        assertEquals(VoipProtocol.CODEC_OPUS, up.getCodec());
        assertTrue(up.isEnd());
        assertEquals(4294967295L, up.getSequence());
        assertEquals(1920, up.getTimestamp());
        assertEquals(Arrays.asList(128), up.getExtensions().ids());
        assertArrayEquals(hex("aabb"), up.getExtensions().get(128));
        assertNull(up.getExtensions().get(1));
        assertArrayEquals(FRAME, up.getFrame());

        VoipVoiceDown positional = (VoipVoiceDown) down(hex(VOICE_POSITIONAL));
        assertEquals(SPEAKER, positional.getSpeaker());
        assertTrue(positional.isPositional());
        assertEquals(128, positional.getRange());
        assertEquals(1.5, positional.getX(), 0);
        assertEquals(64.0, positional.getY(), 0);
        assertEquals(-2.5, positional.getZ(), 0);

        VoipVoiceDown direct = (VoipVoiceDown) down(hex(VOICE_DIRECT));
        assertFalse(direct.isPositional());
        assertEquals(VoipProtocol.CATEGORY_PARTY, direct.getCategory());
        assertEquals(0, direct.getRange());
    }

    @Test
    public void aPacketInTheMiddleOfABufferIsRead() {
        byte[] packet = hex(VOICE_POSITIONAL);
        byte[] buffer = new byte[packet.length + 20];
        Arrays.fill(buffer, (byte) 0x55);
        System.arraycopy(packet, 0, buffer, 7, packet.length);
        VoipPayload payload = VoipPacketCodec.decodeFromRelay(buffer, 7, packet.length, TOKEN);
        assertEquals(VOICE_POSITIONAL, hex(VoipPacketCodec.encode(TOKEN, payload)));
        assertNull(VoipPacketCodec.decodeFromClient(buffer, 7, buffer.length));
        assertNull(VoipPacketCodec.decodeFromClient(buffer, -1, packet.length));
        assertNull(VoipPacketCodec.decodeFromClient(null, 0, 30));
    }

    @Test
    public void aPacketCutShortIsDropped() {
        // Up to the first byte of the frame. Past that a shorter packet is a valid one with a shorter frame.
        int[][] shortest = {
                {VoipHeader.SIZE}, {VoipHeader.SIZE + 8}, {VoipHeader.SIZE + 1},
                {VoipHeader.SIZE + 13}, {VoipHeader.SIZE + 45}};
        String[] packets = {HELLO, PING, BYE, VOICE_UP, VOICE_POSITIONAL};
        for (int i = 0; i < packets.length; i++) {
            byte[] packet = hex(packets[i]);
            boolean fromRelay = packets[i].equals(VOICE_POSITIONAL);
            for (int length = 0; length <= packet.length; length++) {
                byte[] cut = Arrays.copyOf(packet, length);
                VoipPayload payload = fromRelay ? down(cut) : up(cut);
                assertEquals(packets[i] + " at " + length, length >= shortest[i][0], payload != null);
            }
        }
    }

    @Test
    public void otherProtocolsVersionsAndReservedFlagsAreDropped() {
        int[][] changes = {{0, 0}, {0, 1}, {1, 1}, {1, 4}, {2, 0x7F}, {3, VoipProtocol.FLAG_ENCRYPTED}, {3, 0xFF}};
        for (int[] change : changes) {
            byte[] packet = hex(VOICE_UP);
            packet[change[0]] = (byte) change[1];
            assertNull(Arrays.toString(change), up(packet));
        }
        byte[] otherFlags = hex(VOICE_UP);
        otherFlags[3] = (byte) 0xFE;
        assertNotNull(up(otherFlags));
    }

    @Test
    public void aClientOnlyTakesPacketsWithItsOwnToken() {
        byte[] packet = hex(VOICE_POSITIONAL);
        assertNull(VoipPacketCodec.decodeFromRelay(packet, 0, packet.length, OTHER_TOKEN));
        assertNull(VoipPacketCodec.decodeFromRelay(packet, 0, packet.length, null));

        VoipHeader.replaceToken(packet, OTHER_TOKEN);
        assertNull(down(packet));
        assertNotNull(VoipPacketCodec.decodeFromRelay(packet, 0, packet.length, OTHER_TOKEN));
        assertArrayEquals(OTHER_TOKEN, VoipHeader.read(packet, 0, packet.length).getToken());
    }

    @Test
    public void eachDirectionHasItsOwnHello() {
        assertNull(up(hex(HELLO_ACK)));
        assertNull(down(hex(HELLO)));
    }

    @Test
    public void whatLaterRevisionsAddIsSkipped() {
        // An unknown extension, unknown codec and category, unknown voice flags, and more after a ping
        VoipControl hello = (VoipControl) up(hex(HELLO + "7f03010203" + "0500"));
        assertEquals(Arrays.asList(127, 5), hello.getExtensions().ids());
        assertEquals(0x0102030405060708L, ((VoipControl) up(hex(PING + "ffff"))).getPingValue());

        byte[] packet = hex(VOICE_POSITIONAL);
        packet[VoipHeader.SIZE + 1] = 9;
        packet[VoipHeader.SIZE + 2] = (byte) 0xF0;
        packet[VoipHeader.SIZE + 29] = 77;
        VoipVoiceDown voice = (VoipVoiceDown) down(packet);
        assertEquals(9, voice.getCodec());
        assertFalse(voice.isEnd());
        assertEquals(77, voice.getCategory());
    }

    @Test
    public void malformedVoiceIsDropped() {
        assertNull("extensions longer than the packet", up(hex("be031000" + HEADER + "000000ff00000001000003c0480102")));
        assertNull("extension longer than the extensions", up(hex("be031000" + HEADER + "0000000300000001000003c0800900480102")));
        assertNull("one byte left over", up(hex("be031000" + HEADER + "0000000100000001000003c080480102")));

        byte[] unknownMode = hex(VOICE_POSITIONAL);
        unknownMode[VoipHeader.SIZE + 28] = 2;
        assertNull(down(unknownMode));
        byte[] noRange = hex(VOICE_POSITIONAL);
        noRange[VoipHeader.SIZE + 31] = 0;
        assertNull(down(noRange));
    }

    @Test
    public void positionInADirectPacketIsIgnored() {
        byte[] packet = hex(VOICE_POSITIONAL);
        packet[VoipHeader.SIZE + 28] = VoipProtocol.MODE_DIRECT;
        VoipVoiceDown voice = (VoipVoiceDown) down(packet);
        assertEquals(0, voice.getX(), 0);
        assertEquals(0, voice.getZ(), 0);
        assertEquals(0, voice.getRange());
    }

    @Test
    public void positionsRoundAndStopAtTheEnds() {
        VoipVoiceDown voice = VoipVoiceDown.positional(voice(), SPEAKER, 0, 65535, 12550820.51, -1e12, 1e300);
        VoipVoiceDown read = (VoipVoiceDown) down(VoipPacketCodec.encode(TOKEN, voice));
        assertEquals(12550820.51, read.getX(), 1.0 / 64);
        assertEquals(-67108864.0, read.getY(), 0);
        assertEquals(Integer.MAX_VALUE / 32.0, read.getZ(), 0);
        assertEquals(65535, read.getRange());
        for (final double bad : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            rejected(() -> VoipVoiceDown.positional(voice(), SPEAKER, 0, 128, bad, 0, 0));
        }
    }

    @Test
    public void sizeLimitsLeaveRoomForTheRelay() {
        final int max = VoipProtocol.MAX_CLIENT_VOICE_BYTES - VoipHeader.SIZE - VoipVoice.COMMON_BYTES;
        VoipVoiceUp largest = VoipVoiceUp.opus(0, 1, 0, false, new byte[max]);
        byte[] sent = VoipPacketCodec.encode(TOKEN, largest);
        assertEquals(1168, sent.length);
        byte[] relayed = VoipPacketCodec.encode(TOKEN, VoipVoiceDown.positional((VoipVoice) up(sent), SPEAKER, 0, 128, 0, 0, 0));
        assertEquals(1200, relayed.length);
        assertNotNull(down(relayed));

        rejected(() -> VoipPacketCodec.encode(TOKEN, VoipVoiceUp.opus(0, 1, 0, false, new byte[max + 1])));
        assertNull(up(Arrays.copyOf(sent, sent.length + 1)));
        assertNull(down(Arrays.copyOf(relayed, relayed.length + 1)));
    }

    @Test
    public void invalidValuesAreNotEncoded() {
        rejected(() -> VoipPacketCodec.encode(new byte[15], VoipControl.ping(1)));
        rejected(() -> VoipPacketCodec.encode(null, VoipControl.ping(1)));
        rejected(() -> VoipControl.bye(256));
        rejected(() -> VoipVoiceUp.opus(256, 0, 0, false, FRAME));
        rejected(() -> VoipVoiceUp.opus(0, 0x100000000L, 0, false, FRAME));
        rejected(() -> VoipVoiceUp.opus(0, 0, -1, false, FRAME));
        rejected(() -> VoipVoiceUp.opus(0, 0, 0, false, new byte[0]));
        rejected(() -> VoipVoiceDown.positional(voice(), SPEAKER, 0, 0, 0, 0, 0));
        rejected(() -> VoipVoiceDown.direct(voice(), null, 0));
        rejected(() -> VoipExtensions.NONE.with(1, new byte[256]));
        rejected(() -> new VoipVoiceUp(0, 0, 0, 0, 0, VoipExtensions.NONE.with(1, new byte[254]), FRAME));
    }

    @Test
    public void payloadsDoNotShareTheirArrays() {
        byte[] frame = FRAME.clone();
        VoipVoiceUp voice = VoipVoiceUp.opus(0, 0, 0, false, frame);
        frame[0] = 0;
        voice.getFrame()[1] = 0;
        assertArrayEquals(FRAME, voice.getFrame());
    }

    @Test
    public void randomInputNeverThrows() {
        Random random = new Random(3);
        for (int i = 0; i < 200000; i++) {
            byte[] packet = new byte[random.nextInt(120)];
            random.nextBytes(packet);
            if (packet.length >= VoipHeader.SIZE) {
                System.arraycopy(hex("be03"), 0, packet, 0, 2);
                packet[2] = (byte) (random.nextBoolean() ? VoipProtocol.TYPE_VOICE : random.nextInt(8));
                packet[3] = 0;
                VoipHeader.replaceToken(packet, TOKEN);
                if (packet.length > VoipHeader.SIZE + 3) {
                    packet[VoipHeader.SIZE + 3] = (byte) random.nextInt(12);
                }
            }
            VoipPayload up = up(packet);
            VoipPayload down = down(packet);
            // Whatever was accepted can be sent on
            if (up != null) {
                assertNotNull(up(VoipPacketCodec.encode(TOKEN, up)));
            }
            if (down != null) {
                assertNotNull(down(VoipPacketCodec.encode(TOKEN, down)));
            }
        }
    }

    @Test
    public void sequencesCompareAcrossTheWrap() {
        assertEquals(1, VoipProtocol.distance(5, 6));
        assertEquals(-2, VoipProtocol.distance(6, 4));
        assertEquals(3, VoipProtocol.distance(0xFFFFFFFEL, 1));
        assertEquals(-3, VoipProtocol.distance(1, 0xFFFFFFFEL));
    }

    @Test
    public void tokensAreRandomAndSurviveTheOffer() {
        byte[] token = VoipProtocol.newToken();
        assertFalse(Arrays.equals(token, VoipProtocol.newToken()));
        assertArrayEquals(token, VoipProtocol.tokenFromString(VoipProtocol.tokenToString(token)));
        for (String bad : new String[]{null, "", "not base64!", "AAAA", VoipProtocol.tokenToString(token) + "AAAA"}) {
            assertNull(bad, VoipProtocol.tokenFromString(bad));
        }
    }
}
