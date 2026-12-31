package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;

/**
 * The packets that set up, keep alive and end a session. HELLO and HELLO_ACK hold extensions, PING and PONG hold a
 * long that the other side echoes, and BYE holds a reason. Immutable.
 */
public final class VoipControl extends VoipPayload {

    private final int type;
    private final VoipExtensions extensions;
    private final long pingValue;
    private final int byeReason;

    private VoipControl(int type, VoipExtensions extensions, long pingValue, int byeReason) {
        this.type = type;
        this.extensions = extensions;
        this.pingValue = pingValue;
        this.byeReason = byeReason;
    }

    /** Client to relay. */
    public static VoipControl hello(VoipExtensions extensions) {
        return new VoipControl(VoipProtocol.TYPE_HELLO, orNone(extensions), 0L, 0);
    }

    /** Relay to client. */
    public static VoipControl helloAck(VoipExtensions extensions) {
        return new VoipControl(VoipProtocol.TYPE_HELLO_ACK, orNone(extensions), 0L, 0);
    }

    /** @param value anything the sender likes, usually {@code System.nanoTime()} */
    public static VoipControl ping(long value) {
        return new VoipControl(VoipProtocol.TYPE_PING, VoipExtensions.NONE, value, 0);
    }

    /** @param value the value of the ping being answered */
    public static VoipControl pong(long value) {
        return new VoipControl(VoipProtocol.TYPE_PONG, VoipExtensions.NONE, value, 0);
    }

    /** @param reason one of the {@code BYE_} constants in {@link VoipProtocol} */
    public static VoipControl bye(int reason) {
        return new VoipControl(VoipProtocol.TYPE_BYE, VoipExtensions.NONE, 0L, VoipProtocol.checkRange("Reason", reason, 255));
    }

    @Override
    public int getType() {
        return type;
    }

    /** Empty unless this is a HELLO or HELLO_ACK. */
    public VoipExtensions getExtensions() {
        return extensions;
    }

    /** 0 unless this is a PING or PONG. */
    public long getPingValue() {
        return pingValue;
    }

    /** 0 unless this is a BYE. May be a reason this version doesn't know. */
    public int getByeReason() {
        return byeReason;
    }

    @Override
    int size() {
        switch (type) {
            case VoipProtocol.TYPE_PING:
            case VoipProtocol.TYPE_PONG:
                return 8;
            case VoipProtocol.TYPE_BYE:
                return 1;
            default:
                return extensions.size();
        }
    }

    @Override
    void write(ByteBuffer out) {
        switch (type) {
            case VoipProtocol.TYPE_PING:
            case VoipProtocol.TYPE_PONG:
                out.putLong(pingValue);
                break;
            case VoipProtocol.TYPE_BYE:
                out.put((byte) byeReason);
                break;
            default:
                extensions.write(out);
        }
    }

    /** Bytes after the fixed fields of PING, PONG and BYE are ignored. */
    static VoipControl read(int type, ByteBuffer in) {
        switch (type) {
            case VoipProtocol.TYPE_HELLO:
            case VoipProtocol.TYPE_HELLO_ACK:
                VoipExtensions extensions = VoipExtensions.read(in, in.remaining());
                return extensions == null ? null : new VoipControl(type, extensions, 0L, 0);
            case VoipProtocol.TYPE_PING:
            case VoipProtocol.TYPE_PONG:
                return in.remaining() < 8 ? null : new VoipControl(type, VoipExtensions.NONE, in.getLong(), 0);
            case VoipProtocol.TYPE_BYE:
                return in.remaining() < 1 ? null : bye(in.get() & 0xFF);
            default:
                return null;
        }
    }

    private static VoipExtensions orNone(VoipExtensions extensions) {
        return extensions == null ? VoipExtensions.NONE : extensions;
    }
}
