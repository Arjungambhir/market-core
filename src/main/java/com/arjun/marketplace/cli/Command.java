package com.arjun.marketplace.cli;

import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import java.math.BigDecimal;

public sealed interface Command permits
        Command.Register,
        Command.CreateListing,
        Command.DeleteListing,
        Command.GetListing,
        Command.GetCategory,
        Command.GetTopCategory {

    record Register(String username) implements Command {
    }

    record CreateListing(
            String username,
            String title,
            String description,
            BigDecimal price,
            String category) implements Command {
    }

    record DeleteListing(String username, long listingId) implements Command {
    }

    record GetListing(String username, long listingId) implements Command {
    }

    record GetCategory(
            String username,
            String category,
            SortField sortField,
            SortOrder sortOrder) implements Command {
    }

    record GetTopCategory(String username) implements Command {
    }
}
