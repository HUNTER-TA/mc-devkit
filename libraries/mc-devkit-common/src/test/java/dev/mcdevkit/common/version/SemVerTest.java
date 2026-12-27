package dev.mcdevkit.common.version;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SemVerTest {

    @Test
    void parsesValidSemanticVersions() {
        SemVer v1 = SemVer.parse("v1.2.3").orElseThrow();
        assertEquals(1, v1.major());
        assertEquals(2, v1.minor());
        assertEquals(3, v1.patch());
        assertFalse(v1.isPreRelease());
        assertEquals("1.2.3", v1.toString());

        SemVer vPre = SemVer.parse("2.0.0-rc.1+build.42").orElseThrow();
        assertEquals(2, vPre.major());
        assertEquals(0, vPre.minor());
        assertEquals(0, vPre.patch());
        assertTrue(vPre.isPreRelease());
        assertEquals("rc.1", vPre.preRelease());
    }

    @Test
    void comparesStableAndPreReleaseCorrectly() {
        SemVer snapshot = SemVer.parse("1.0.0-SNAPSHOT").orElseThrow();
        SemVer alpha = SemVer.parse("1.0.0-alpha.1").orElseThrow();
        SemVer beta = SemVer.parse("1.0.0-beta.1").orElseThrow();
        SemVer stable = SemVer.parse("1.0.0").orElseThrow();
        SemVer next = SemVer.parse("1.0.1").orElseThrow();

        assertTrue(stable.isNewerThan(snapshot));
        assertTrue(stable.isNewerThan(beta));
        assertTrue(beta.isNewerThan(alpha));
        assertTrue(next.isNewerThan(stable));
        assertFalse(stable.isNewerThan(stable));
    }

    @Test
    void returnsEmptyOnInvalidStrings() {
        assertTrue(SemVer.parse("").isEmpty());
        assertTrue(SemVer.parse("not-a-version").isEmpty());
    }
}
