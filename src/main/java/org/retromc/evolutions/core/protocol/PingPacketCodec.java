package org.retromc.evolutions.core.protocol;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/**
 * Wire format of packet 222: one long. The server sends its {@code System.nanoTime()} and the client echoes it back.
 */
public final class PingPacketCodec {

    public static final int PACKET_ID = 222;

    /** Bytes on the wire. */
    public static final int SIZE = 8;

    private PingPacketCodec() {
    }

    public static long read(DataInput in) throws IOException {
        return in.readLong();
    }

    public static void write(DataOutput out, long time) throws IOException {
        out.writeLong(time);
    }
}
