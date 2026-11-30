package com.tennistracker.cli;

import com.tennistracker.model.Match;
import com.tennistracker.storage.MatchRepository;
import com.tennistracker.util.ScoreValidator;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

/**
 * CLI subcommand that validates and records a completed tennis match.
 * Validates score and date formats at the CLI boundary so corrupt records never reach storage.
 * Implements Callable<Integer> rather than Runnable so Picocli receives an explicit exit status.
 */
@Command(
        name = "add",
        mixinStandardHelpOptions = true,
        description = "Log a completed tennis match."
)
public final class AddMatchCommand implements Callable<Integer> {

    @Spec
    private CommandSpec spec;

    @Option(names = {"-o", "--opponent"}, required = true, description = "Opponent name.")
    private String opponent;

    @Option(names = {"-s", "--score"}, required = true, description = "Match score (e.g., \"6-4 7-5\").")
    private String score;

    @Option(
            names = {"-d", "--date"},
            description = "Match date in YYYY-MM-DD format (defaults to today)."
    )
    private String dateInput;

    @Option(
            names = {"-n", "--notes"},
            defaultValue = "",
            description = "Optional post-match notes (e.g., \"Strong second serve, struggled on backhand slice\")."
    )
    private String notes;

    @Override
    public Integer call() {
        String trimmedOpponent = opponent == null ? "" : opponent.trim();
        if (trimmedOpponent.isEmpty()) {
            // Throwing ParameterException lets Picocli print usage hints and exit with code 2
            // rather than failing with an unhandled stack trace.
            throw new ParameterException(spec.commandLine(), "Opponent name cannot be blank.");
        }

        if (!ScoreValidator.isValid(score)) {
            throw new ParameterException(
                    spec.commandLine(),
                    "Invalid score format: '" + score + "'. Expected 2 or 3 sets like \"6-4 3-6 10-8\"."
            );
        }

        LocalDate matchDate = parseMatchDate(dateInput);
        // Short 8-character UUID prefix keeps terminal output readable while avoiding collisions
        // when logging multiple matches on the same day.
        String id = UUID.randomUUID().toString().substring(0, 8);

        Match match = new Match(id, trimmedOpponent, score.trim(), matchDate, notes);
        MatchRepository repository = new MatchRepository();
        try {
            repository.save(match);
        } catch (IOException ex) {
            // Convert checked storage I/O failures into ParameterException so Picocli exits
            // cleanly with a readable message instead of dumping a raw stack trace.
            throw new ParameterException(
                    spec.commandLine(),
                    "Failed to save match to storage: " + ex.getMessage(),
                    ex
            );
        }

        String noteSuffix = match.getNotes().isEmpty() ? "" : " | Notes: " + match.getNotes();
        System.out.println("Saved match [" + match.getId() + "] vs " + match.getOpponent()
                + " (" + match.getScore() + ") on " + match.getDate() + noteSuffix);
        return 0;
    }

    private LocalDate parseMatchDate(String rawDate) {
        // Defaulting omitted dates to LocalDate.now() reduces friction when logging a match
        // right after playing, while still allowing backdated entries via --date.
        if (rawDate == null || rawDate.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(rawDate.trim());
        } catch (DateTimeParseException ex) {
            throw new ParameterException(
                    spec.commandLine(),
                    "Invalid date '" + rawDate + "'. Use YYYY-MM-DD format."
            );
        }
    }
}
