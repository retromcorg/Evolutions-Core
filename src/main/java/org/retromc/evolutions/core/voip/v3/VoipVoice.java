package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;

/**
 * The part of a voice packet that is the same in both directions: stream (u8), codec (u8), flags (u8), extension
 * length (u8), sequence (u32), timestamp (u32). The extensions and then one codec frame end the packet.
 */
public abstract class VoipVoice extends VoipPayload {

    static final int COMMON_BYTES = 12;
    static final int MAX_EXTENSION_BYTES = 255;

    private final int stream;
    private final int codec;
    private final int flags;
    private final long sequence;
    private final long timestamp;
    private final VoipExtensions extensions;
    private final byte[] frame;

    VoipVoice(int stream, int codec, int flags, long sequence, long timestamp, VoipExtensions extensions, byte[] frame) {
        this.stream = VoipProtocol.checkRange("Stream", stream, 255);
        this.codec = VoipProtocol.checkRange("Codec", codec, 255);
        this.flags = VoipProtocol.checkRange("Flags", flags, 255);
        this.sequence = VoipProtocol.checkU32("Sequence", sequence);
        this.timestamp = VoipProtocol.checkU32("Timestamp", timestamp);
        this.extensions = extensions == null ? VoipExtensions.NONE : extensions;
        if (this.extensions.size() > MAX_EXTENSION_BYTES) {
            throw new IllegalArgumentException("Voice extensions are at most " + MAX_EXTENSION_BYTES + " bytes together");
        }
        if (frame == null || (frame.length == 0 && !isEnd())) {
            throw new IllegalArgumentException("Only the end of speech may have an empty frame");
        }
        this.frame = frame.clone();
    }

    @Override
    public final int getType() {
        return VoipProtocol.TYPE_VOICE;
    }

    /** Which of the speaker's sources this is. Each has its own sequence, timestamps and decoder. */
    public final int getStream() {
        return stream;
    }

    /** May be a codec this version doesn't know. Check it before decoding the frame. */
    public final int getCodec() {
        return codec;
    }

    public final int getFlags() {
        return flags;
    }

    /** The speaker goes quiet after this packet. */
    public final boolean isEnd() {
        return (flags & VoipProtocol.VOICE_FLAG_END) != 0;
    }

    /** Goes up by one per packet of the stream and wraps after 2^32 - 1. See {@link VoipProtocol#distance}. */
    public final long getSequence() {
        return sequence;
    }

    /** When the frame starts, in 1/48000 s. Wraps after 2^32 - 1. */
    public final long getTimestamp() {
        return timestamp;
    }

    public final VoipExtensions getExtensions() {
        return extensions;
    }

    /** A copy of the codec frame. Can only be empty at the end of speech. */
    public final byte[] getFrame() {
        return frame.clone();
    }

    @Override
    int size() {
        return COMMON_BYTES + extensions.size() + frame.length;
    }

    @Override
    void write(ByteBuffer out) {
        out.put((byte) stream);
        out.put((byte) codec);
        out.put((byte) flags);
        out.put((byte) extensions.size());
        out.putInt((int) sequence);
        out.putInt((int) timestamp);
        writeRelayFields(out);
        extensions.write(out);
        out.put(frame);
    }

    void writeRelayFields(ByteBuffer out) {
    }
}
