package com.tennistracker.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * Root command for the tennis match tracker CLI.
 * Delegates match logging and listing to subcommands so each operation stays isolated.
 */
@Command(
        name = "tennis-tracker",
        mixinStandardHelpOptions = true,
        version = "tennis-tracker 0.1.0",
        description = "Track tennis matches from the command line.",
        subcommands = {
                AddMatchCommand.class,
                ListMatchesCommand.class
        }
)
public final class TennisTrackerApp implements Runnable {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new TennisTrackerApp()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }
}