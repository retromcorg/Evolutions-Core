package org.retromc.evolutions.core.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SemVerTest {

    @Test
    public void comparesEachPartNumerically() {
        assertEquals(SemVer.Result.SAME, SemVer.compare("2.0.9", "2.0.9"));
        assertEquals(SemVer.Result.NEWER, SemVer.compare("2.0.10", "2.0.9"));
        assertEquals(SemVer.Result.OLDER, SemVer.compare("2.0.9", "2.0.10"));
        assertEquals(SemVer.Result.NEWER, SemVer.compare("2.1.0", "2.0.99"));
        assertEquals(SemVer.Result.OLDER, SemVer.compare("1.9.9", "2.0.0"));
    }

    @Test
    public void ignoresSuffixAndWhitespace() {
        assertEquals(SemVer.Result.SAME, SemVer.compare("2.1.0-SNAPSHOT", "2.1.0"));
        assertEquals(SemVer.Result.NEWER, SemVer.compare(" 2.1.0-260101-1200-abcdef ", "2.0.9"));
    }

    @Test
    public void anythingThatIsNotThreeNumbersIsUnknown() {
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare(null, "2.0.0"));
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare("2.0.0", null));
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare("2.0", "2.0.0"));
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare("2.0.0.1", "2.0.0"));
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare("2.0.x", "2.0.0"));
        assertEquals(SemVer.Result.UNKNOWN, SemVer.compare("", "2.0.0"));
    }
}
