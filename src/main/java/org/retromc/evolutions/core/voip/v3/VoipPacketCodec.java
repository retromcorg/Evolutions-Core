package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;

/**
 * Turns datagrams into payloads and back. Decoding never throws: anything malformed, and anything of a type this
 * version doesn't know, comes back as null and should be dropped without an answer.
 * <p>
 * A relay reads the {@link VoipHeader} first to find the session its token belongs to, then calls
 * {@link #decodeFromClient}. A client calls {@link #decodeFromRelay} with its own token.
 */
public final class VoipPacketCodec {

    private VoipPacketCodec() {
    }

    /**
     * @param token the token of the client this packet is to or from, never another client's
     * @throws IllegalArgumentException if the token has the wrong size or the packet would be too large
     */
    public static byte[] encode(byte[] token, VoipPayload payload) {
        VoipProtocol.checkToken(token);
        int size = VoipHeader.SIZE + payload.size();
        if (size > payload.maxDatagram()) {
            throw new IllegalArgumentException("Packet of " + size + " bytes, the limit is " + payload.maxDatagram());
        }
        ByteBuffer out = ByteBuffer.allocate(size);
        VoipHeader.write(out, payload.getType(), token);
        payload.write(out);
        return out.array();
    }

    /** Decodes a packet a client sent. The caller has to check the token, see {@link VoipHeader#read}. */
    public static VoipPayload decodeFromClient(byte[] data, int offset, int length) {
        VoipHeader header = VoipHeader.read(data, offset, length);
        if (header == null || header.getType() == VoipProtocol.TYPE_HELLO_ACK) {
            return null;
        }
        ByteBuffer in = payload(data, offset, length);
        if (header.getType() != VoipProtocol.TYPE_VOICE) {
            return VoipControl.read(header.getType(), in);
        }
        return length > VoipProtocol.MAX_CLIENT_VOICE_BYTES ? null : readVoice(in, false);
    }

    /** Decodes a packet the relay sent. Null as well if it doesn't carry this client's token. */
    public static VoipPayload decodeFromRelay(byte[] data, int offset, int length, byte[] token) {
        VoipHeader header = VoipHeader.read(data, offset, length);
        if (header == null || !header.hasToken(token) || header.getType() == VoipProtocol.TYPE_HELLO) {
            return null;
        }
        ByteBuffer in = payload(data, offset, length);
        if (header.getType() != VoipProtocol.TYPE_VOICE) {
            return VoipControl.read(header.getType(), in);
        }
        return readVoice(in, true);
    }

    private static ByteBuffer payload(byte[] data, int offset, int length) {
        return ByteBuffer.wrap(data, offset + VoipHeader.SIZE, length - VoipHeader.SIZE);
    }

    private static VoipVoice readVoice(ByteBuffer in, boolean fromRelay) {
        if (in.remaining() < VoipVoice.COMMON_BYTES) {
            return null;
        }
        int stream = in.get() & 0xFF;
        int codec = in.get() & 0xFF;
        int flags = in.get() & 0xFF;
        int extensionLength = in.get() & 0xFF;
        long sequence = in.getInt() & VoipProtocol.MAX_U32;
        long timestamp = in.getInt() & VoipProtocol.MAX_U32;
        if (fromRelay) {
            return VoipVoiceDown.read(in, stream, codec, flags, extensionLength, sequence, timestamp);
        }
        VoipExtensions extensions = VoipExtensions.read(in, extensionLength);
        if (extensions == null) {
            return null;
        }
        byte[] frame = readFrame(in, flags);
        return frame == null ? null : new VoipVoiceUp(stream, codec, flags, sequence, timestamp, extensions, frame);
    }

    /** The rest of the packet. Null if it is empty and this isn't the end of speech. */
    static byte[] readFrame(ByteBuffer in, int flags) {
        if (!in.hasRemaining() && (flags & VoipProtocol.VOICE_FLAG_END) == 0) {
            return null;
        }
        byte[] frame = new byte[in.remaining()];
        in.get(frame);
        return frame;
    }
}
