package org.retromc.evolutions.core.protocol;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * Wire format of packet 221, which carries one encoded JSON event in either direction:
 * an int char count, then that many UTF-16 chars.
 * <p>
 * Each platform keeps its own packet class and delegates here.
 */
public final class JsonEventPacketCodec {

    public static final int PACKET_ID = 221;

    /** Longest allowed JSON string, in chars (two bytes each on the wire). */
    public static final int MAX_PACKET_SIZE = 256000;

    private JsonEventPacketCodec() {
    }

    public static String read(DataInput in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > MAX_PACKET_SIZE) {
            throw new IOException("Invalid JSON data length: " + length + ", min: 0, max: " + MAX_PACKET_SIZE);
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(in.readChar());
        }
        return sb.toString();
    }

    public static void write(DataOutput out, String json) throws IOException {
        if (json == null) {
            throw new IOException("JSON data is null");
        }
        if (json.length() > MAX_PACKET_SIZE) {
            throw new IOException("JSON data exceeds maximum allowed size");
        }

        out.writeInt(json.length());
        out.writeChars(json);
    }

    /** Bytes {@link #write} produces for this string. */
    public static int size(String json) {
        return json == null ? 0 : 4 + 2 * json.length();
    }
}
