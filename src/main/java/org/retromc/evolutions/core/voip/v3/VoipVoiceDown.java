package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;
import java.util.UUID;

/**
 * Voice from the relay to a listener. After the common fields it has the speaker (16 bytes), mode (u8), category
 * (u8), range in blocks (u16) and position (three i32, in 1/32 of a block). Immutable.
 */
public final class VoipVoiceDown extends VoipVoice {

    private static final double UNITS_PER_BLOCK = 32.0;

    private final UUID speaker;
    private final int mode;
    private final int category;
    private final int range;
    private final int x;
    private final int y;
    private final int z;

    private VoipVoiceDown(int stream, int codec, int flags, long sequence, long timestamp, VoipExtensions extensions, byte[] frame,
                          UUID speaker, int mode, int category, int range, int x, int y, int z) {
        super(stream, codec, flags, sequence, timestamp, extensions, frame);
        if (speaker == null) {
            throw new IllegalArgumentException("No speaker");
        }
        this.speaker = speaker;
        this.mode = mode;
        this.category = VoipProtocol.checkRange("Category", category, 255);
        this.range = VoipProtocol.checkRange("Range", range, 65535);
        if (mode == VoipProtocol.MODE_POSITIONAL && range == 0) {
            throw new IllegalArgumentException("Positional voice needs a range");
        }
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Voice heard from a place in the listener's world.
     *
     * @param range how many blocks away the relay lets it be heard, 1 to 65535. The client decides how it fades.
     */
    public static VoipVoiceDown positional(VoipVoice voice, UUID speaker, int category, int range, double x, double y, double z) {
        return new VoipVoiceDown(voice.getStream(), voice.getCodec(), voice.getFlags(), voice.getSequence(), voice.getTimestamp(),
                voice.getExtensions(), voice.getFrame(), speaker, VoipProtocol.MODE_POSITIONAL, category, range,
                toFixed(x), toFixed(y), toFixed(z));
    }

    /** Voice without a position, such as a party's. The speaker's position is not sent, so it isn't given away. */
    public static VoipVoiceDown direct(VoipVoice voice, UUID speaker, int category) {
        return new VoipVoiceDown(voice.getStream(), voice.getCodec(), voice.getFlags(), voice.getSequence(), voice.getTimestamp(),
                voice.getExtensions(), voice.getFrame(), speaker, VoipProtocol.MODE_DIRECT, category, 0, 0, 0, 0);
    }

    public UUID getSpeaker() {
        return speaker;
    }

    public boolean isPositional() {
        return mode == VoipProtocol.MODE_POSITIONAL;
    }

    /** {@link VoipProtocol#MODE_POSITIONAL} or {@link VoipProtocol#MODE_DIRECT}. */
    public int getMode() {
        return mode;
    }

    /** For display only. Treat one this version doesn't know as {@link VoipProtocol#CATEGORY_PROXIMITY}. */
    public int getCategory() {
        return category;
    }

    /** How far the voice carries, in blocks. 0 if not positional. */
    public int getRange() {
        return range;
    }

    /** Blocks. 0 if not positional. */
    public double getX() {
        return x / UNITS_PER_BLOCK;
    }

    /** Blocks. 0 if not positional. */
    public double getY() {
        return y / UNITS_PER_BLOCK;
    }

    /** Blocks. 0 if not positional. */
    public double getZ() {
        return z / UNITS_PER_BLOCK;
    }

    @Override
    int size() {
        return super.size() + VoipProtocol.RELAY_FIELDS_BYTES;
    }

    @Override
    void writeRelayFields(ByteBuffer out) {
        out.putLong(speaker.getMostSignificantBits());
        out.putLong(speaker.getLeastSignificantBits());
        out.put((byte) mode);
        out.put((byte) category);
        out.putShort((short) range);
        out.putInt(x);
        out.putInt(y);
        out.putInt(z);
    }

    /** Reads the relay's fields, the extensions and the frame. Null if they are malformed or the mode is unknown. */
    static VoipVoiceDown read(ByteBuffer in, int stream, int codec, int flags, int extensionLength, long sequence, long timestamp) {
        if (in.remaining() < VoipProtocol.RELAY_FIELDS_BYTES) {
            return null;
        }
        UUID speaker = new UUID(in.getLong(), in.getLong());
        int mode = in.get() & 0xFF;
        int category = in.get() & 0xFF;
        int range = in.getShort() & 0xFFFF;
        int x = in.getInt();
        int y = in.getInt();
        int z = in.getInt();
        if (mode == VoipProtocol.MODE_DIRECT) {
            range = x = y = z = 0;
        }
        else if (mode != VoipProtocol.MODE_POSITIONAL || range == 0) {
            return null;
        }
        VoipExtensions extensions = VoipExtensions.read(in, extensionLength);
        if (extensions == null) {
            return null;
        }
        byte[] frame = VoipPacketCodec.readFrame(in, flags);
        return frame == null ? null : new VoipVoiceDown(stream, codec, flags, sequence, timestamp, extensions, frame,
                speaker, mode, category, range, x, y, z);
    }

    /** Rounds to the nearest 1/32 of a block. Positions past the ends of an i32 stop there. */
    private static int toFixed(double blocks) {
        if (Double.isNaN(blocks) || Double.isInfinite(blocks)) {
            throw new IllegalArgumentException("Position must be a finite number");
        }
        long units = Math.round(blocks * UNITS_PER_BLOCK);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, units));
    }
}
