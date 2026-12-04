package com.arjun.marketplace.service;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import com.arjun.marketplace.domain.User;
import com.arjun.marketplace.exception.CategoryNotFoundException;
import com.arjun.marketplace.exception.InvalidCommandException;
import com.arjun.marketplace.exception.ListingDoesNotExistException;
import com.arjun.marketplace.exception.ListingNotFoundException;
import com.arjun.marketplace.exception.ListingOwnerMismatchException;
import com.arjun.marketplace.repository.ListingRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public final class DefaultListingService implements ListingService {

    private final UserService userService;
    private final ListingRepository listingRepository;
    private final Clock clock;

    public DefaultListingService(UserService userService, ListingRepository listingRepository, Clock clock) {
        this.userService = Objects.requireNonNull(userService);
        this.listingRepository = Objects.requireNonNull(listingRepository);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public long createListing(String username, String title, String description, BigDecimal price, String category) {
        User seller = userService.getAuthenticatedUser(username);

        if (title == null || title.isBlank()) {
            throw new InvalidCommandException("title must not be blank");
        }
        if (description == null) {
            throw new InvalidCommandException("description must not be null");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCommandException("price must be non-negative");
        }
        if (category == null || category.isBlank()) {
            throw new InvalidCommandException("category must not be blank");
        }

        long id = listingRepository.nextId();
        LocalDateTime createdAt = LocalDateTime.now(clock);
        Listing listing = new Listing(
                id,
                title,
                description,
                price,
                category,
                seller.username(),
                seller.normalizedUsername(),
                createdAt);

        listingRepository.save(listing);
        return id;
    }

    @Override
    public void deleteListing(String username, long listingId) {
        User requester = userService.getAuthenticatedUser(username);
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(ListingDoesNotExistException::new);

        if (!listing.isOwnedBy(requester)) {
            throw new ListingOwnerMismatchException();
        }
        listingRepository.deleteById(listingId);
    }

    @Override
    public Listing getListing(String username, long listingId) {
        userService.getAuthenticatedUser(username);
        return listingRepository.findById(listingId)
                .orElseThrow(ListingNotFoundException::new);
    }

    @Override
    public List<Listing> getCategoryListings(
            String username, String category, SortField sortField, SortOrder sortOrder) {
        userService.getAuthenticatedUser(username);
        Objects.requireNonNull(sortField);
        Objects.requireNonNull(sortOrder);

        if (category == null || !listingRepository.categoryExists(category)) {
            throw new CategoryNotFoundException();
        }
        return listingRepository.findByCategory(category, sortField, sortOrder);
    }

    @Override
    public String getTopCategory(String username) {
        userService.getAuthenticatedUser(username);
        return listingRepository.findTopCategory()
                .orElseThrow(CategoryNotFoundException::new);
    }
}
