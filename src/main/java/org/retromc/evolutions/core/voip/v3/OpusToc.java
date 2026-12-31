package org.retromc.evolutions.core.voip.v3;

/**
 * What an Opus packet says about itself in its first bytes (RFC 6716, section 3). Lets a relay check a packet, and a
 * client time it, without decoding the audio.
 */
public final class OpusToc {

    private static final int[] SILK_DURATIONS = {480, 960, 1920, 2880};
    private static final int[] HYBRID_DURATIONS = {480, 960};
    private static final int[] CELT_DURATIONS = {120, 240, 480, 960};

    private final int duration;
    private final int channels;

    private OpusToc(int duration, int channels) {
        this.duration = duration;
        this.channels = channels;
    }

    /**
     * Null if the packet is empty, its frame count is malformed, or it is longer than
     * {@link VoipProtocol#MAX_FRAME_DURATION}. The audio itself is not checked.
     */
    public static OpusToc read(byte[] packet) {
        if (packet == null || packet.length == 0) {
            return null;
        }
        int toc = packet[0] & 0xFF;
        int frames;
        switch (toc & 0x03) {
            case 0:
                frames = 1;
                break;
            case 1:
                // Two frames of the same size
                if ((packet.length - 1) % 2 != 0) {
                    return null;
                }
                frames = 2;
                break;
            case 2:
                // Two frames, with the size of the first after the TOC
                if (packet.length < 2) {
                    return null;
                }
                frames = 2;
                break;
            default:
                if (packet.length < 2) {
                    return null;
                }
                frames = packet[1] & 0x3F;
        }
        int duration = frames * frameDuration(toc >> 3);
        if (duration == 0 || duration > VoipProtocol.MAX_FRAME_DURATION) {
            return null;
        }
        return new OpusToc(duration, (toc & 0x04) != 0 ? 2 : 1);
    }

    private static int frameDuration(int config) {
        if (config < 12) {
            return SILK_DURATIONS[config & 0x03];
        }
        if (config < 16) {
            return HYBRID_DURATIONS[config & 0x01];
        }
        return CELT_DURATIONS[config & 0x03];
    }

    /** Length of the audio in 1/48000 s, which is how far the timestamp moves on. 960 is 20 ms. */
    public int getDuration() {
        return duration;
    }

    /** 1 or 2. A mono decoder can decode both. */
    public int getChannels() {
        return channels;
    }
}
