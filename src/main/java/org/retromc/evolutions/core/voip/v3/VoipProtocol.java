package org.retromc.evolutions.core.voip.v3;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Constants of voice protocol version 3, the UDP protocol between a client and a voice relay. The full description
 * is in {@code docs/voip.md}. Everything on the wire is big-endian.
 */
public final class VoipProtocol {

    /** First byte of every packet. Version 1 packets start with 0 or 1, so a relay can serve both on one port. */
    public static final int MAGIC = 0xBE;
    public static final int VERSION = 3;

    public static final int TOKEN_BYTES = 16;

    /** Largest datagram, so that packets are not fragmented on ordinary links. */
    public static final int MAX_DATAGRAM_BYTES = 1200;
    /** Bytes the relay adds to a voice packet: speaker, mode, category, range and position. */
    public static final int RELAY_FIELDS_BYTES = 32;
    /** Largest voice packet a client may send. It leaves room for what the relay adds. */
    public static final int MAX_CLIENT_VOICE_BYTES = MAX_DATAGRAM_BYTES - RELAY_FIELDS_BYTES;

    public static final int TYPE_HELLO = 0x01;
    public static final int TYPE_HELLO_ACK = 0x02;
    public static final int TYPE_PING = 0x03;
    public static final int TYPE_PONG = 0x04;
    public static final int TYPE_BYE = 0x05;
    public static final int TYPE_VOICE = 0x10;

    /** Header flag reserved for encryption. Packets that have it set are dropped. */
    public static final int FLAG_ENCRYPTED = 0x01;

    public static final int STREAM_MICROPHONE = 0;
    public static final int STREAM_MUSIC = 1;

    /** The only codec every client has to support. */
    public static final int CODEC_OPUS = 0;

    /** Voice flag: the last packet before the speaker goes quiet. */
    public static final int VOICE_FLAG_END = 0x01;

    /** Comes from the position in the packet. How it fades with distance is up to the client. */
    public static final int MODE_POSITIONAL = 0;
    /** Has no position, so distance does not apply. */
    public static final int MODE_DIRECT = 1;

    public static final int CATEGORY_PROXIMITY = 0;
    public static final int CATEGORY_PARTY = 1;
    public static final int CATEGORY_BROADCAST = 2;

    public static final int BYE_UNSPECIFIED = 0;
    public static final int BYE_LEAVING = 1;
    public static final int BYE_REPLACED = 2;
    public static final int BYE_TIMEOUT = 3;
    public static final int BYE_SHUTDOWN = 4;
    public static final int BYE_NOT_ALLOWED = 5;

    /** Timestamps count at this rate whatever rate the audio was captured at. */
    public static final int TIMESTAMP_RATE = 48000;
    /** Shortest audio a client may send in one packet, 20 ms, in timestamp units. */
    public static final int MIN_FRAME_DURATION = TIMESTAMP_RATE / 1000 * 20;
    /** Longest audio one packet may hold, 60 ms, in timestamp units. */
    public static final int MAX_FRAME_DURATION = TIMESTAMP_RATE / 1000 * 60;

    /** Used when the offer leaves the field out. */
    public static final int DEFAULT_KEEPALIVE_MS = 5000;
    /** Used when the offer leaves the field out. */
    public static final int DEFAULT_TIMEOUT_MS = 15000;

    static final long MAX_U32 = 0xFFFFFFFFL;

    private static final SecureRandom RANDOM = new SecureRandom();

    private VoipProtocol() {
    }

    /** A new random session token. Make one for every offer and never log it. */
    public static byte[] newToken() {
        byte[] token = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(token);
        return token;
    }

    /** The form a token has in the offer: standard base64. */
    public static String tokenToString(byte[] token) {
        checkToken(token);
        return Base64.getEncoder().encodeToString(token);
    }

    /** Null if the string isn't base64 of exactly {@link #TOKEN_BYTES} bytes. */
    public static byte[] tokenFromString(String token) {
        if (token == null) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(token);
            return bytes.length == TOKEN_BYTES ? bytes : null;
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * How far a sequence number or timestamp is ahead of another, allowing for wrap around. Negative if it is behind.
     */
    public static int distance(long from, long to) {
        return (int) (to - from);
    }

    static void checkToken(byte[] token) {
        if (token == null || token.length != TOKEN_BYTES) {
            throw new IllegalArgumentException("A token is " + TOKEN_BYTES + " bytes");
        }
    }

    static int checkRange(String name, int value, int max) {
        if (value < 0 || value > max) {
            throw new IllegalArgumentException(name + " must be 0 to " + max + ", got " + value);
        }
        return value;
    }

    static long checkU32(String name, long value) {
        if (value < 0 || value > MAX_U32) {
            throw new IllegalArgumentException(name + " must be 0 to " + MAX_U32 + ", got " + value);
        }
        return value;
    }
}
