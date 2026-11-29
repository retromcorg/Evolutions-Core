package org.retromc.evolutions.core.protocol;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class PacketCodecTest {

    private static byte[] writeJson(String json) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        JsonEventPacketCodec.write(new DataOutputStream(bytes), json);
        return bytes.toByteArray();
    }

    private static String readJson(byte[] bytes) throws IOException {
        return JsonEventPacketCodec.read(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    @Test
    public void jsonRoundTripsIncludingNonAscii() throws IOException {
        String json = "{\"type\":\"CENTER_MESSAGE\",\"data\":{\"message\":\"§aHéllo 😀\"}}";
        byte[] bytes = writeJson(json);
        assertEquals(JsonEventPacketCodec.size(json), bytes.length);
        assertEquals(json, readJson(bytes));
    }

    @Test
    public void wireFormatIsIntLengthThenUtf16Chars() throws IOException {
        assertArrayEquals(new byte[]{0, 0, 0, 2, 0, '{', 0, '}'}, writeJson("{}"));
    }

    @Test
    public void emptyStringRoundTrips() throws IOException {
        assertEquals("", readJson(writeJson("")));
    }

    @Test
    public void maxSizeIsAcceptedAndOneMoreIsRejected() throws IOException {
        char[] chars = new char[JsonEventPacketCodec.MAX_PACKET_SIZE];
        Arrays.fill(chars, 'a');
        String max = new String(chars);
        assertEquals(max, readJson(writeJson(max)));

        try {
            writeJson(max + "a");
            fail("oversize write was accepted");
        } catch (IOException expected) {
        }
    }

    @Test
    public void badLengthsAreRejectedOnRead() throws IOException {
        int[] lengths = {-1, JsonEventPacketCodec.MAX_PACKET_SIZE + 1, Integer.MAX_VALUE};
        for (int length : lengths) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            new DataOutputStream(bytes).writeInt(length);
            try {
                readJson(bytes.toByteArray());
                fail("length " + length + " was accepted");
            } catch (IOException expected) {
            }
        }
    }

    @Test(expected = IOException.class)
    public void nullJsonIsRejectedOnWrite() throws IOException {
        writeJson(null);
    }

    @Test
    public void pingRoundTrips() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PingPacketCodec.write(new DataOutputStream(bytes), 123456789012345L);
        assertEquals(PingPacketCodec.SIZE, bytes.size());
        assertEquals(123456789012345L, PingPacketCodec.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()))));
    }

    @Test
    public void idsMatchTheDeployedProtocol() {
        assertEquals(221, JsonEventPacketCodec.PACKET_ID);
        assertEquals(222, PingPacketCodec.PACKET_ID);
        assertEquals(40, ConnectionType.BETA_EVOLUTIONS_V1);
        assertEquals(41, ConnectionType.BETA_EVOLUTIONS_V2);
    }
}
