package io.github.ivanarroyo28.ojoallink.analysis.rule;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LevenshteinTest {

    @Test
    void sameWordIsZero() {
        assertEquals(0, Levenshtein.distance("nequi", "nequi"));
    }

    @Test
    void oneChangeAddOrRemoveIsOne() {
        assertEquals(1, Levenshtein.distance("paypa1", "paypal"));       // cambiar
        assertEquals(1, Levenshtein.distance("nequii", "nequi"));        // agregar
        assertEquals(1, Levenshtein.distance("bancolmbia", "bancolombia")); // quitar
    }

    @Test
    void emptyWordIsTheLengthOfTheOther() {
        assertEquals(5, Levenshtein.distance("", "nequi"));
        assertEquals(5, Levenshtein.distance("nequi", ""));
    }

    @Test
    void classicExample() {
        assertEquals(3, Levenshtein.distance("kitten", "sitting"));
    }
}
