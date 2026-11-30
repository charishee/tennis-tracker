package com.tennistracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tennistracker.model.Match;
import com.tennistracker.storage.MatchRepository;
import com.tennistracker.util.ScoreValidator;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TennisTrackerTest {

    @Test
    void scoreValidatorAcceptsStandardAndTiebreakScores() {
        assertTrue(ScoreValidator.isValid("6-4, 6-3"));
        assertTrue(ScoreValidator.isValid("7-6(5), 4-6, 10-8"));
    }

    @Test
    void scoreValidatorRejectsMalformedInput() {
        assertFalse(ScoreValidator.isValid(""));
        assertFalse(ScoreValidator.isValid("won in two sets"));
        assertFalse(ScoreValidator.isValid("6-4; 6-3"));
    }

    @Test
    void repositoryPersistsAndReloadsMatches(@TempDir Path tempDir) throws IOException {
        // Use an isolated @TempDir file so test runs never mutate the user's real match log.
        Path storageFile = tempDir.resolve("matches.json");
        MatchRepository repository = new MatchRepository(storageFile);

        Match expected = new Match(
                "abc12345",
                "Jordan Lee",
                "6-4, 7-5",
                LocalDate.of(2026, 11, 18),
                "Deep second serves on ad side"
        );
        repository.save(expected);

        List<Match> loaded = repository.findAll();
        assertEquals(1, loaded.size());
        assertEquals("abc12345", loaded.get(0).getId());
        assertEquals("Jordan Lee", loaded.get(0).getOpponent());
        assertEquals("6-4, 7-5", loaded.get(0).getScore());
        assertEquals(LocalDate.of(2026, 11, 18), loaded.get(0).getDate());
        assertEquals("Deep second serves on ad side", loaded.get(0).getNotes());
    }

    @Test
    void matchNormalizesNullNotesToEmptyString() {
        // Ensures older JSON records created before the notes field was added deserialize cleanly.
        Match match = new Match("def67890", "Alex Rivera", "6-3, 6-4", LocalDate.of(2026, 11, 12), null);
        assertEquals("", match.getNotes());
    }
}
