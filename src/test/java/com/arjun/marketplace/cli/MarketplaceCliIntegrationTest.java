package com.arjun.marketplace.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.arjun.marketplace.repository.InMemoryListingRepository;
import com.arjun.marketplace.repository.InMemoryUserRepository;
import com.arjun.marketplace.service.DefaultListingService;
import com.arjun.marketplace.service.DefaultUserService;
import com.arjun.marketplace.service.ListingService;
import com.arjun.marketplace.service.UserService;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class MarketplaceCliIntegrationTest {

    @Test
    void reproducesExactAssignmentExampleFlow() {
        String stdin = """
                REGISTER user1
                CREATE_LISTING user1 'Phone model 8' 'Black color, brand new' 1000 'Electronics'
                GET_LISTING user1 100001
                CREATE_LISTING user1 'Black shoes' 'Training shoes' 100 'Sports'
                REGISTER user2
                REGISTER user2
                CREATE_LISTING user2 'T-shirt' 'White color' 20 'Sports'
                GET_LISTING user1 100003
                GET_CATEGORY user1 'Fashion' sort_time asc
                GET_CATEGORY user1 'Sports' sort_time dsc
                GET_CATEGORY user1 'Sports' sort_price dsc
                GET_TOP_CATEGORY user1
                DELETE_LISTING user1 100003
                DELETE_LISTING user2 100003
                GET_TOP_CATEGORY user2
                DELETE_LISTING user1 100002
                GET_TOP_CATEGORY user1
                GET_TOP_CATEGORY user3
                """;

        String expectedStdout = """
                Success
                100001
                Phone model 8|Black color, brand new|1000|2019-02-22 12:34:56|Electronics|user1
                100002
                Success
                Error - user already existing
                100003
                T-shirt|White color|20|2019-02-22 12:34:58|Sports|user2
                Error - category not found
                T-shirt|White color|20|2019-02-22 12:34:58|Sports|user2
                Black shoes|Training shoes|100|2019-02-22 12:34:57|Sports|user1
                Black shoes|Training shoes|100|2019-02-22 12:34:57|Sports|user1
                T-shirt|White color|20|2019-02-22 12:34:58|Sports|user2
                Sports
                Error - listing owner mismatch
                Success
                Sports
                Success
                Electronics
                Error - unknown user
                """;

        // Three CREATE_LISTING calls produce 12:34:56, 12:34:57, 12:34:58 respectively
        Clock steppedClock = new SteppedClock(
                ZoneId.of("UTC"),
                Instant.parse("2019-02-22T12:34:56Z"),
                Instant.parse("2019-02-22T12:34:57Z"),
                Instant.parse("2019-02-22T12:34:58Z"));

        String actualStdout = executeCli(stdin, steppedClock, false);
        assertEquals(expectedStdout, actualStdout);
    }

    @Test
    void interactivePromptModeEmitsPromptAndErrorMessagesToStdout() {
        String stdin = """
                REGISTER user1
                REGISTER USER1
                BAD_COMMAND
                """;

        String expectedStdout = """
                # Success
                # Error - user already existing
                # Error - invalid command: unknown command 'BAD_COMMAND'
                """ + "# ";

        String actualStdout = executeCli(stdin, Clock.systemUTC(), true);
        assertEquals(expectedStdout, actualStdout);
    }

    @Test
    void formatsDecimalPricesWithoutTrailingZerosOrScientificNotation() {
        String stdin = """
                REGISTER user1
                CREATE_LISTING user1 'Mug' 'Ceramic' 10.50 'Home'
                GET_LISTING user1 100001
                """;

        Clock fixedClock = Clock.fixed(Instant.parse("2024-01-02T03:04:05Z"), ZoneId.of("UTC"));
        String actualStdout = executeCli(stdin, fixedClock, false);
        assertEquals("""
                Success
                100001
                Mug|Ceramic|10.5|2024-01-02 03:04:05|Home|user1
                """, actualStdout);
    }

    @Test
    void handlesEmptyInputAndRecoversAfterValidationErrors() {
        assertEquals("", executeCli("", Clock.systemUTC(), false));

        String stdin = """

                REGISTER user1
                CREATE_LISTING user1 '   ' 'Desc' 10 'Home'
                CREATE_LISTING user1 'Lamp' 'Warm light' 0.00 'Home'
                GET_LISTING user1 100001
                """;
        Clock fixedClock = Clock.fixed(Instant.parse("2024-06-01T08:00:00Z"), ZoneId.of("UTC"));
        String actualStdout = executeCli(stdin, fixedClock, false);
        assertEquals("""
                Success
                Error - invalid command: title must not be blank
                100001
                Lamp|Warm light|0|2024-06-01 08:00:00|Home|user1
                """, actualStdout);
    }

    private static String executeCli(String stdin, Clock clock, boolean interactivePrompt) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(stdin));

        UserService userService = new DefaultUserService(new InMemoryUserRepository());
        ListingService listingService = new DefaultListingService(userService, new InMemoryListingRepository(), clock);
        CommandDispatcher dispatcher = new CommandDispatcher(userService, listingService, new OutputFormatter());
        MarketplaceCli cli = new MarketplaceCli(
                in, out, new CommandParser(), dispatcher, interactivePrompt);

        cli.run();
        return outBytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static final class SteppedClock extends Clock {
        private final ZoneId zone;
        private final Instant[] instants;
        private int index;

        private SteppedClock(ZoneId zone, Instant... instants) {
            this.zone = zone;
            this.instants = instants;
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new SteppedClock(zone, instants);
        }

        @Override
        public Instant instant() {
            int current = Math.min(index, instants.length - 1);
            index++;
            return instants[current];
        }
    }
}
