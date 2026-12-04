package com.arjun.marketplace.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import com.arjun.marketplace.exception.InvalidCommandException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    void parsesBlankLinesAsEmpty() {
        assertTrue(parser.parse("").isEmpty());
        assertTrue(parser.parse("   \t  ").isEmpty());
        assertTrue(parser.parse(null).isEmpty());
    }

    @Test
    void parsesCreateListingWithSingleQuotedMultiWordArguments() {
        Optional<Command> parsed = parser.parse(
                "CREATE_LISTING user1 'Phone model 8' 'Black color, brand new' 1000 'Electronics'");

        assertEquals(
                Optional.of(new Command.CreateListing(
                        "user1",
                        "Phone model 8",
                        "Black color, brand new",
                        new BigDecimal("1000"),
                        "Electronics")),
                parsed);
    }

    @Test
    void parsesGetCategoryCommand() {
        Optional<Command> parsed = parser.parse("GET_CATEGORY user1 'Sports' sort_price dsc");

        assertEquals(
                Optional.of(new Command.GetCategory("user1", "Sports", SortField.PRICE, SortOrder.DSC)),
                parsed);
    }

    @Test
    void parsesCreateListingWithEscapedQuoteAndEmptyDescription() {
        Optional<Command> parsed = parser.parse(
                "CREATE_LISTING user1 'Men\\'s Jacket' '' 19.99 'Fashion'");

        assertEquals(
                Optional.of(new Command.CreateListing(
                        "user1",
                        "Men's Jacket",
                        "",
                        new BigDecimal("19.99"),
                        "Fashion")),
                parsed);
    }

    @Test
    void parsesCommandsWithExtraWhitespaceAndTabs() {
        Optional<Command> parsed = parser.parse(
                "  CREATE_LISTING\t user1   'Phone model 8'   'Brand new'   1000   'Electronics'  ");

        assertEquals(
                Optional.of(new Command.CreateListing(
                        "user1",
                        "Phone model 8",
                        "Brand new",
                        new BigDecimal("1000"),
                        "Electronics")),
                parsed);
    }

    @Test
    void rejectsMalformedCommandsAndInvalidArguments() {
        assertThrows(InvalidCommandException.class, () -> parser.parse("UNKNOWN_CMD user1"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("REGISTER"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("REGISTER user1 extra"));
        assertThrows(InvalidCommandException.class, () ->
                parser.parse("CREATE_LISTING user1 'Unclosed quote 'desc' 100 'Books'"));
        assertThrows(InvalidCommandException.class, () ->
                parser.parse("CREATE_LISTING user1 'Title' 'Desc' -5 'Books'"));
        assertThrows(InvalidCommandException.class, () ->
                parser.parse("CREATE_LISTING user1 'Title' 'Desc' abc 'Books'"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("GET_LISTING user1 notanumber"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("DELETE_LISTING user1 0"));
        assertThrows(InvalidCommandException.class, () ->
                parser.parse("GET_CATEGORY user1 'Sports' sort_name asc"));
        assertThrows(InvalidCommandException.class, () ->
                parser.parse("GET_CATEGORY user1 'Sports' sort_time up"));
    }
}
