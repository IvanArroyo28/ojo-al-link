package io.github.ivanarroyo28.ojoallink.analysis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VerdictTest {

    @Test
    void scoreBoundaries() {
        assertEquals(Verdict.SAFE, Verdict.fromScore(0));
        assertEquals(Verdict.SAFE, Verdict.fromScore(29));
        assertEquals(Verdict.SUSPICIOUS, Verdict.fromScore(30));
        assertEquals(Verdict.SUSPICIOUS, Verdict.fromScore(59));
        assertEquals(Verdict.DANGEROUS, Verdict.fromScore(60));
        assertEquals(Verdict.DANGEROUS, Verdict.fromScore(100));
    }
}
