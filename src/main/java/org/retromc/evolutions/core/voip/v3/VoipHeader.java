package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * The 20 bytes every packet starts with: magic (u8), version (u8), type (u8), flags (u8), session token (16 bytes).
 * A relay reads this first to find the session, before it decodes the rest.
 */
public final class VoipHeader {

    public static final int SIZE = 4 + VoipProtocol.TOKEN_BYTES;

    private static final int TOKEN_OFFSET = 4;

    private final int type;
    private final int flags;
    private final byte[] token;

    private VoipHeader(int type, int flags, byte[] token) {
        this.type = type;
        this.flags = flags;
        this.token = token;
    }

    /**
     * Null if this isn't a version 3 packet, is larger than allowed, or has the reserved encryption flag set. The type
     * may be one this version doesn't know.
     */
    public static VoipHeader read(byte[] data, int offset, int length) {
        if (data == null || offset < 0 || length < SIZE || length > VoipProtocol.MAX_DATAGRAM_BYTES || offset > data.length - length) {
            return null;
        }
        if ((data[offset] & 0xFF) != VoipProtocol.MAGIC || (data[offset + 1] & 0xFF) != VoipProtocol.VERSION) {
            return null;
        }
        int flags = data[offset + 3] & 0xFF;
        if ((flags & VoipProtocol.FLAG_ENCRYPTED) != 0) {
            return null;
        }
        int tokenStart = offset + TOKEN_OFFSET;
        byte[] token = Arrays.copyOfRange(data, tokenStart, tokenStart + VoipProtocol.TOKEN_BYTES);
        return new VoipHeader(data[offset + 2] & 0xFF, flags, token);
    }

    static void write(ByteBuffer out, int type, byte[] token) {
        out.put((byte) VoipProtocol.MAGIC);
        out.put((byte) VoipProtocol.VERSION);
        out.put((byte) type);
        out.put((byte) 0);
        out.put(token);
    }

    /**
     * Overwrites the token of an encoded packet, so a relay can encode a voice packet once and send it to every
     * listener with the listener's own token.
     */
    public static void replaceToken(byte[] packet, byte[] token) {
        VoipProtocol.checkToken(token);
        if (packet == null || packet.length < SIZE) {
            throw new IllegalArgumentException("Not an encoded packet");
        }
        System.arraycopy(token, 0, packet, TOKEN_OFFSET, VoipProtocol.TOKEN_BYTES);
    }

    public int getType() {
        return type;
    }

    public int getFlags() {
        return flags;
    }

    public byte[] getToken() {
        return token.clone();
    }

    /** Compares in constant time. */
    public boolean hasToken(byte[] expected) {
        return expected != null && MessageDigest.isEqual(token, expected);
    }
}
