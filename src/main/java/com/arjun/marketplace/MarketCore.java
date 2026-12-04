package com.arjun.marketplace;

import com.arjun.marketplace.cli.CommandDispatcher;
import com.arjun.marketplace.cli.CommandParser;
import com.arjun.marketplace.cli.MarketplaceCli;
import com.arjun.marketplace.cli.OutputFormatter;
import com.arjun.marketplace.repository.InMemoryListingRepository;
import com.arjun.marketplace.repository.InMemoryUserRepository;
import com.arjun.marketplace.repository.ListingRepository;
import com.arjun.marketplace.repository.UserRepository;
import com.arjun.marketplace.service.DefaultListingService;
import com.arjun.marketplace.service.DefaultUserService;
import com.arjun.marketplace.service.ListingService;
import com.arjun.marketplace.service.UserService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public final class MarketCore {

    private MarketCore() {
    }

    public static void main(String[] args) {
        boolean interactivePrompt = resolvePromptMode(args);
        MarketplaceCli cli = createCli(
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out,
                Clock.systemDefaultZone(),
                interactivePrompt);
        cli.run();
    }

    static MarketplaceCli createCli(
            BufferedReader in,
            PrintStream out,
            Clock clock,
            boolean interactivePrompt) {
        UserRepository userRepository = new InMemoryUserRepository();
        ListingRepository listingRepository = new InMemoryListingRepository();
        UserService userService = new DefaultUserService(userRepository);
        ListingService listingService = new DefaultListingService(userService, listingRepository, clock);
        CommandDispatcher dispatcher = new CommandDispatcher(userService, listingService, new OutputFormatter());
        return new MarketplaceCli(in, out, new CommandParser(), dispatcher, interactivePrompt);
    }

    private static boolean resolvePromptMode(String[] args) {
        for (String arg : args) {
            if ("--prompt".equals(arg)) {
                return true;
            }
            if ("--no-prompt".equals(arg)) {
                return false;
            }
        }
        return System.console() != null;
    }
}
