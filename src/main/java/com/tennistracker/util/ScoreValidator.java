package com.tennistracker.util;

import java.util.regex.Pattern;

/**
 * Validates raw tennis score strings at the CLI boundary before persistence,
 * preventing malformed match records from entering the JSON store.
 */
public final class ScoreValidator {

    // Non-capturing group keeps tiebreak points optional on standard sets while
    // allowing us to enforce that 7-6 sets explicitly include a tiebreak score.
    private static final Pattern SET_PATTERN =
            Pattern.compile("^(\\d{1,2})-(\\d{1,2})(?:\\((\\d{1,2})\\))?$");

    private ScoreValidator() {
    }

    public static boolean isValid(String rawScore) {
        if (rawScore == null || rawScore.isBlank()) {
            return false;
        }

        // Users frequently paste scores with commas (e.g., "6-4, 6-3") from tournament
        // draw sheets; normalizing commas to spaces avoids rejecting common formats.
        String normalized = rawScore.trim().replace(",", " ");
        String[] sets = normalized.split("\\s+");

        // Junior and adult USTA/UTR singles formats supported by this tracker are
        // best-of-three sets, so a completed match must have 2 or 3 set tokens.
        if (sets.length < 2 || sets.length > 3) {
            return false;
        }

        for (int i = 0; i < sets.length; i++) {
            boolean isDecidingThirdSet = (i == 2);
            if (!isValidSet(sets[i], isDecidingThirdSet)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isValidSet(String setToken, boolean allowMatchTiebreak) {
        var matcher = SET_PATTERN.matcher(setToken);
        if (!matcher.matches()) {
            return false;
        }

        int p1Games = Integer.parseInt(matcher.group(1));
        int p2Games = Integer.parseInt(matcher.group(2));
        String tiebreakGroup = matcher.group(3);

        // Evaluate winner/loser game counts symmetrically so set validation does not
        // depend on whether the user logged a win (6-4) or a loss (4-6).
        int high = Math.max(p1Games, p2Games);
        int low = Math.min(p1Games, p2Games);

        if (high == 6 && low <= 4) {
            return tiebreakGroup == null;
        }

        // 7-5 resolves by a two-game margin without a tiebreak, whereas 7-6 always
        // requires a tiebreak score in standard tennis rules.
        if (high == 7 && low == 5) {
            return tiebreakGroup == null;
        }
        if (high == 7 && low == 6) {
            return tiebreakGroup != null;
        }

        // Many USTA/UTR tournaments replace a full third set with a 10-point match
        // tiebreak (win by 2); disallowing this in sets 1 and 2 catches typos like "10-8" early.
        if (allowMatchTiebreak && high >= 10 && (high - low) == 2 && tiebreakGroup == null) {
            return true;
        }

        return false;
    }
}