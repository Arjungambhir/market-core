package com.arjun.marketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import com.arjun.marketplace.exception.CategoryNotFoundException;
import com.arjun.marketplace.exception.ListingDoesNotExistException;
import com.arjun.marketplace.exception.ListingNotFoundException;
import com.arjun.marketplace.exception.ListingOwnerMismatchException;
import com.arjun.marketplace.exception.UnknownUserException;
import com.arjun.marketplace.repository.InMemoryListingRepository;
import com.arjun.marketplace.repository.InMemoryUserRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultListingServiceTest {

    private MutableClock clock;
    private UserService userService;
    private ListingService listingService;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2019-02-22T12:34:56Z"), ZoneId.of("UTC"));
        userService = new DefaultUserService(new InMemoryUserRepository());
        listingService = new DefaultListingService(userService, new InMemoryListingRepository(), clock);
    }

    @Test
    void unknownUserIsRejectedAcrossAllListingOperations() {
        assertThrows(UnknownUserException.class, () ->
                listingService.createListing("nobody", "Item", "Desc", BigDecimal.TEN, "Books"));
        assertThrows(UnknownUserException.class, () -> listingService.getListing("nobody", 100001L));
        assertThrows(UnknownUserException.class, () -> listingService.deleteListing("nobody", 100001L));
        assertThrows(UnknownUserException.class, () ->
                listingService.getCategoryListings("nobody", "Books", SortField.TIME, SortOrder.ASC));
        assertThrows(UnknownUserException.class, () -> listingService.getTopCategory("nobody"));
    }

    @Test
    void ownershipCheckIsCaseInsensitiveAndBlocksOtherUsers() {
        userService.register("Alice");
        userService.register("Bob");

        long id = listingService.createListing("alice", "Watch", "Silver", new BigDecimal("250"), "Fashion");

        Listing fetchedByBob = listingService.getListing("bob", id);
        assertEquals("Alice", fetchedByBob.sellerUsername());

        ListingOwnerMismatchException mismatch = assertThrows(ListingOwnerMismatchException.class,
                () -> listingService.deleteListing("bob", id));
        assertEquals("Error - listing owner mismatch", mismatch.getMessage());

        // Registered as "Alice", deleting as "ALICE" succeeds due to case-insensitive user identity
        listingService.deleteListing("ALICE", id);

        ListingNotFoundException notFound =
                assertThrows(ListingNotFoundException.class, () -> listingService.getListing("alice", id));
        assertEquals("Error - not found", notFound.getMessage());

        ListingDoesNotExistException doesNotExist =
                assertThrows(ListingDoesNotExistException.class, () -> listingService.deleteListing("alice", id));
        assertEquals("Error - listing does not exist", doesNotExist.getMessage());
    }

    @Test
    void categorySortingAndTopCategoryHandleEmptyAndTiedStates() {
        userService.register("user1");
        userService.register("user2");

        assertThrows(CategoryNotFoundException.class, () -> listingService.getTopCategory("user1"));

        long id1 = listingService.createListing("user1", "Phone", "Black", new BigDecimal("1000"), "Electronics");
        clock.advanceSeconds(1);
        long id2 = listingService.createListing("user1", "Shoes", "Running", new BigDecimal("100"), "Sports");
        clock.advanceSeconds(1);
        long id3 = listingService.createListing("user2", "T-shirt", "White", new BigDecimal("20"), "Sports");

        List<Listing> priceAsc = listingService.getCategoryListings("user1", "Sports", SortField.PRICE, SortOrder.ASC);
        assertEquals(List.of(id3, id2), priceAsc.stream().map(Listing::id).toList());

        List<Listing> priceDsc = listingService.getCategoryListings("user1", "Sports", SortField.PRICE, SortOrder.DSC);
        assertEquals(List.of(id2, id3), priceDsc.stream().map(Listing::id).toList());

        List<Listing> timeAsc = listingService.getCategoryListings("user1", "Sports", SortField.TIME, SortOrder.ASC);
        assertEquals(List.of(id2, id3), timeAsc.stream().map(Listing::id).toList());

        assertEquals("Sports", listingService.getTopCategory("user1"));

        // Case-sensitive category lookup
        assertThrows(CategoryNotFoundException.class, () ->
                listingService.getCategoryListings("user1", "sports", SortField.TIME, SortOrder.ASC));

        // Delete one Sports listing -> tie between Sports (100002) and Electronics (100001)
        listingService.deleteListing("user2", id3);
        assertEquals("Sports", listingService.getTopCategory("user1"));

        // Delete last Sports listing -> category emptied
        listingService.deleteListing("user1", id2);
        assertThrows(CategoryNotFoundException.class, () ->
                listingService.getCategoryListings("user1", "Sports", SortField.TIME, SortOrder.ASC));
        assertEquals("Electronics", listingService.getTopCategory("user1"));

        listingService.deleteListing("user1", id1);
        assertThrows(CategoryNotFoundException.class, () -> listingService.getTopCategory("user1"));
    }

    private static final class MutableClock extends Clock {
        private Instant current;
        private final ZoneId zone;

        private MutableClock(Instant initial, ZoneId zone) {
            this.current = initial;
            this.zone = zone;
        }

        void advanceSeconds(long seconds) {
            current = current.plusSeconds(seconds);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(current, zone);
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
