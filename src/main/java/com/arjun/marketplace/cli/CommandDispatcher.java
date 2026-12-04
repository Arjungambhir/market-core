package com.arjun.marketplace.cli;

import com.arjun.marketplace.service.ListingService;
import com.arjun.marketplace.service.UserService;
import java.util.List;
import java.util.Objects;

public final class CommandDispatcher {

    private final UserService userService;
    private final ListingService listingService;
    private final OutputFormatter formatter;

    public CommandDispatcher(UserService userService, ListingService listingService, OutputFormatter formatter) {
        this.userService = Objects.requireNonNull(userService);
        this.listingService = Objects.requireNonNull(listingService);
        this.formatter = Objects.requireNonNull(formatter);
    }

    public List<String> dispatch(Command command) {
        return switch (command) {
            case Command.Register(var username) -> {
                userService.register(username);
                yield List.of("Success");
            }
            case Command.CreateListing(var username, var title, var description, var price, var category) -> {
                long id = listingService.createListing(username, title, description, price, category);
                yield List.of(Long.toString(id));
            }
            case Command.DeleteListing(var username, var listingId) -> {
                listingService.deleteListing(username, listingId);
                yield List.of("Success");
            }
            case Command.GetListing(var username, var listingId) ->
                    List.of(formatter.formatListing(listingService.getListing(username, listingId)));
            case Command.GetCategory(var username, var category, var sortField, var sortOrder) ->
                    formatter.formatListings(
                            listingService.getCategoryListings(username, category, sortField, sortOrder));
            case Command.GetTopCategory(var username) ->
                    List.of(listingService.getTopCategory(username));
        };
    }
}
