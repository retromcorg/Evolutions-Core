package org.retromc.evolutions.core.voip.v3;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class OpusTocTest {

    /** RFC 6716 table 2, in 1/48000 s. */
    private static final int[] DURATIONS = {
            480, 960, 1920, 2880, 480, 960, 1920, 2880, 480, 960, 1920, 2880, // SILK
            480, 960, 480, 960, // Hybrid
            120, 240, 480, 960, 120, 240, 480, 960, 120, 240, 480, 960, 120, 240, 480, 960}; // CELT

    private static byte[] packet(int config, boolean stereo, int code, int... rest) {
        byte[] out = new byte[1 + rest.length];
        out[0] = (byte) (config << 3 | (stereo ? 4 : 0) | code);
        for (int i = 0; i < rest.length; i++) {
            out[i + 1] = (byte) rest[i];
        }
        return out;
    }

    private static void check(int expected, byte[] packet) {
        OpusToc toc = OpusToc.read(packet);
        if (expected > VoipProtocol.MAX_FRAME_DURATION) {
            assertNull(toc);
        }
        else {
            assertNotNull(toc);
            assertEquals(expected, toc.getDuration());
        }
    }

    @Test
    public void everyConfigurationAndFrameCount() {
        for (int config = 0; config < 32; config++) {
            check(DURATIONS[config], packet(config, false, 0, 1, 2));
            check(DURATIONS[config] * 2, packet(config, false, 1, 1, 2));
            check(DURATIONS[config] * 2, packet(config, false, 2, 1, 2, 3));
            for (int count = 1; count < 64; count++) {
                check(DURATIONS[config] * count, packet(config, false, 3, 0xC0 | count, 1));
            }
        }
    }

    @Test
    public void channels() {
        assertEquals(1, OpusToc.read(packet(9, false, 0, 1)).getChannels());
        assertEquals(2, OpusToc.read(packet(9, true, 0, 1)).getChannels());
    }

    @Test
    public void malformedPacketsAreNull() {
        assertNull(OpusToc.read(null));
        assertNull(OpusToc.read(new byte[0]));
        assertNull("uneven halves", OpusToc.read(packet(9, false, 1, 1)));
        assertNull("no size of the first frame", OpusToc.read(packet(9, false, 2)));
        assertNull("no frame count", OpusToc.read(packet(9, false, 3)));
        assertNull("no frames", OpusToc.read(packet(9, false, 3, 0)));
        assertNotNull("a silent frame is only the first byte", OpusToc.read(packet(9, false, 0)));
    }
}
