package com.arjun.marketplace.cli;

import com.arjun.marketplace.exception.MarketplaceException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class MarketplaceCli {

    private static final String PROMPT = "# ";

    private final BufferedReader in;
    private final PrintStream out;
    private final CommandParser parser;
    private final CommandDispatcher dispatcher;
    private final boolean interactivePrompt;

    public MarketplaceCli(
            BufferedReader in,
            PrintStream out,
            CommandParser parser,
            CommandDispatcher dispatcher,
            boolean interactivePrompt) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
        this.parser = Objects.requireNonNull(parser);
        this.dispatcher = Objects.requireNonNull(dispatcher);
        this.interactivePrompt = interactivePrompt;
    }

    public void run() {
        try {
            while (true) {
                if (interactivePrompt) {
                    out.print(PROMPT);
                    out.flush();
                }
                String line = in.readLine();
                if (line == null) {
                    break;
                }
                processLine(line);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed while reading STDIN", ex);
        }
    }

    private void processLine(String line) {
        try {
            Optional<Command> parsed = parser.parse(line);
            if (parsed.isEmpty()) {
                return;
            }
            List<String> outputs = dispatcher.dispatch(parsed.get());
            for (String output : outputs) {
                out.println(output);
            }
        } catch (MarketplaceException ex) {
            out.println(ex.getMessage());
        }
    }
}
