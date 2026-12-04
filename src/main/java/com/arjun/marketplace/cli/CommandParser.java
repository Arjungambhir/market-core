package com.arjun.marketplace.cli;

import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import com.arjun.marketplace.exception.InvalidCommandException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class CommandParser {

    public Optional<Command> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        List<String> tokens = tokenize(line);
        if (tokens.isEmpty()) {
            return Optional.empty();
        }

        String commandName = tokens.get(0);
        Command parsed = switch (commandName) {
            case "REGISTER" -> {
                requireArgCount(tokens, 2, commandName);
                yield new Command.Register(tokens.get(1));
            }
            case "CREATE_LISTING" -> {
                requireArgCount(tokens, 6, commandName);
                yield new Command.CreateListing(
                        tokens.get(1),
                        tokens.get(2),
                        tokens.get(3),
                        parsePrice(tokens.get(4)),
                        tokens.get(5));
            }
            case "DELETE_LISTING" -> {
                requireArgCount(tokens, 3, commandName);
                yield new Command.DeleteListing(tokens.get(1), parseListingId(tokens.get(2)));
            }
            case "GET_LISTING" -> {
                requireArgCount(tokens, 3, commandName);
                yield new Command.GetListing(tokens.get(1), parseListingId(tokens.get(2)));
            }
            case "GET_CATEGORY" -> {
                requireArgCount(tokens, 5, commandName);
                yield new Command.GetCategory(
                        tokens.get(1),
                        tokens.get(2),
                        SortField.fromToken(tokens.get(3)),
                        SortOrder.fromToken(tokens.get(4)));
            }
            case "GET_TOP_CATEGORY" -> {
                requireArgCount(tokens, 2, commandName);
                yield new Command.GetTopCategory(tokens.get(1));
            }
            default -> throw new InvalidCommandException("unknown command '" + commandName + "'");
        };

        return Optional.of(parsed);
    }

    private static List<String> tokenize(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inToken = false;
        boolean inSingleQuotes = false;
        boolean closedQuoteInCurrentToken = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inSingleQuotes) {
                if (ch == '\\' && i + 1 < line.length() && line.charAt(i + 1) == '\'') {
                    current.append('\'');
                    i++;
                } else if (ch == '\'') {
                    inSingleQuotes = false;
                    closedQuoteInCurrentToken = true;
                } else {
                    current.append(ch);
                }
            } else if (Character.isWhitespace(ch)) {
                if (inToken) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    inToken = false;
                    closedQuoteInCurrentToken = false;
                }
            } else if (ch == '\'') {
                if (inToken) {
                    throw new InvalidCommandException("unexpected quote inside token");
                }
                inSingleQuotes = true;
                inToken = true;
            } else {
                if (closedQuoteInCurrentToken) {
                    throw new InvalidCommandException("unexpected character after closing quote");
                }
                current.append(ch);
                inToken = true;
            }
        }

        if (inSingleQuotes) {
            throw new InvalidCommandException("unclosed single quote");
        }
        if (inToken) {
            tokens.add(current.toString());
        }
        return tokens;
    }

    private static void requireArgCount(List<String> tokens, int expected, String commandName) {
        if (tokens.size() != expected) {
            throw new InvalidCommandException(
                    commandName + " expects " + (expected - 1) + " argument(s) but got " + (tokens.size() - 1));
        }
    }

    private static BigDecimal parsePrice(String raw) {
        try {
            BigDecimal price = new BigDecimal(raw);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidCommandException("price must not be negative");
            }
            return price;
        } catch (NumberFormatException ex) {
            throw new InvalidCommandException("invalid price '" + raw + "'");
        }
    }

    private static long parseListingId(String raw) {
        try {
            long id = Long.parseLong(raw);
            if (id <= 0) {
                throw new InvalidCommandException("listing id must be positive");
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new InvalidCommandException("invalid listing id '" + raw + "'");
        }
    }
}
