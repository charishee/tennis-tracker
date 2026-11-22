package com.tennistracker.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for tennis score validation boundary rules.
 * Focuses on tennis-specific edge cases (tiebreak requirements, symmetric losses, and
 * 3rd-set match tiebreaks) rather than trivial regex syntax alone.
 */
final class ScoreValidatorTest {

    @Test
    void acceptsValidTwoAndThreeSetScores() {
        // Verify symmetric game logic works for both match wins (6-4) and match losses (3-6).
        assertTrue(ScoreValidator.isValid("6-4 3-6 7-5"));
        // Verify comma-separated draw-sheet scores normalize cleanly into valid set tokens.
        assertTrue(ScoreValidator.isValid("6-4, 6-3"));
        // Verify 7-6 sets pass when tiebreak points are included, and 10-point match
        // tiebreaks pass when played as the deciding third set.
        assertTrue(ScoreValidator.isValid("7-6(4) 4-6 10-8"));
    }

    @Test
    void rejectsMalformedOrRuleViolatingScores() {
        assertFalse(ScoreValidator.isValid(null));
        assertFalse(ScoreValidator.isValid("   "));
        // Incomplete single-set strings must fail because best-of-three requires 2 or 3 sets.
        assertFalse(ScoreValidator.isValid("6-4"));
        // Standard tennis rules require a tiebreak score whenever a set reaches 7-6.
        assertFalse(ScoreValidator.isValid("7-6 6-4"));
        // 10-point match tiebreaks are only valid as a deciding 3rd set, never in set 1 or 2.
        assertFalse(ScoreValidator.isValid("10-8 6-3"));
    }
}