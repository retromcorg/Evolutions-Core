package org.retromc.evolutions.core.utils;

import org.junit.Test;

import java.awt.Color;

import static org.junit.Assert.assertEquals;

public class TagColorTest {

    @Test
    public void inlinedHsbMatchesAwt() {
        float[] saturations = {0.0F, 0.3F, 0.7F, 1.0F};
        float[] brightnesses = {0.0F, 0.5F, 0.95F, 1.0F};
        for (int i = 0; i <= 3000; i++) {
            float hue = i / 3000.0F;
            for (float saturation : saturations) {
                for (float brightness : brightnesses) {
                    assertEquals("h=" + hue + " s=" + saturation + " b=" + brightness,
                            Color.HSBtoRGB(hue, saturation, brightness),
                            TagColor.hsbToRgb(hue, saturation, brightness));
                }
            }
        }
    }

    @Test
    public void fixedColorsReturnTheirRgb() {
        assertEquals(0xFFAA00, TagColor.GOLD.getRGB());
        assertEquals(0x000000, TagColor.BLACK.getRGB());
    }
}
