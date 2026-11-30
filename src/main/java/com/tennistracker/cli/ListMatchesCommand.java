package com.tennistracker.cli;

import com.tennistracker.model.Match;
import com.tennistracker.storage.MatchRepository;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

/**
 * CLI subcommand that reads and prints persisted tennis matches.
 * Implements Callable<Integer> rather than Runnable so Picocli receives an explicit exit status
 * consistent with AddMatchCommand.
 */
@Command(
        name = "list",
        mixinStandardHelpOptions = true,
        description = "List all recorded tennis matches."
)
public final class ListMatchesCommand implements Callable<Integer> {

    @Spec
    private CommandSpec spec;

    @Override
    public Integer call() {
        MatchRepository repository = new MatchRepository();
        List<Match> matches;
        try {
            matches = repository.findAll();
        } catch (IOException ex) {
            // Convert checked storage I/O failures into ParameterException so Picocli exits
            // cleanly with a readable message instead of dumping a raw stack trace.
            throw new ParameterException(
                    spec.commandLine(),
                    "Failed to read matches from storage: " + ex.getMessage(),
                    ex
            );
        }

        // Treat an empty match history as a normal state (exit code 0) with a clear message
        // rather than throwing an error, since first-time users will run `list` before logging matches.
        if (matches.isEmpty()) {
            System.out.println("No matches recorded yet.");
            return 0;
        }

        // Single-line pipe-delimited output keeps terminal scanning fast and makes records
        // easy to grep or pipe into shell tools without complex table-wrapping logic.
        for (Match match : matches) {
            String notePart = (match.getNotes() == null || match.getNotes().isEmpty())
                    ? ""
                    : " | Notes: " + match.getNotes();
            System.out.println(match.getDate() + " | vs " + match.getOpponent()
                    + " | " + match.getScore() + " [" + match.getId() + "]" + notePart);
        }
        return 0;
    }
}
