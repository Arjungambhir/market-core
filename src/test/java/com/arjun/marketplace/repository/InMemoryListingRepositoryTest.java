package com.arjun.marketplace.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryListingRepositoryTest {

    private InMemoryListingRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryListingRepository();
    }

    @Test
    void sequentialIdsStartAt100001() {
        assertEquals(100001L, repository.nextId());
        assertEquals(100002L, repository.nextId());
        assertEquals(100003L, repository.nextId());
    }

    @Test
    void equalPricesAndEqualTimestampsArePreservedDeterministically() {
        LocalDateTime sameTime = LocalDateTime.of(2024, 5, 1, 10, 0, 0);
        Listing first = listing(100001L, "Item A", "100", "Electronics", sameTime);
        Listing second = listing(100002L, "Item B", "100", "Electronics", sameTime);
        Listing third = listing(100003L, "Item C", "100", "Electronics", sameTime);

        repository.save(first);
        repository.save(second);
        repository.save(third);

        List<Listing> byPriceAsc = repository.findByCategory("Electronics", SortField.PRICE, SortOrder.ASC);
        assertEquals(List.of(first, second, third), byPriceAsc);

        List<Listing> byPriceDsc = repository.findByCategory("Electronics", SortField.PRICE, SortOrder.DSC);
        assertEquals(List.of(third, second, first), byPriceDsc);

        List<Listing> byTimeAsc = repository.findByCategory("Electronics", SortField.TIME, SortOrder.ASC);
        assertEquals(List.of(first, second, third), byTimeAsc);

        List<Listing> byTimeDsc = repository.findByCategory("Electronics", SortField.TIME, SortOrder.DSC);
        assertEquals(List.of(third, second, first), byTimeDsc);
    }

    @Test
    void numericallyEqualPricesWithDifferentScalesAreOrderedWithoutCollisions() {
        LocalDateTime t1 = LocalDateTime.of(2024, 5, 1, 10, 0, 0);
        Listing plain = listing(100001L, "Item 100", "100", "Books", t1);
        Listing scaled = listing(100002L, "Item 100.00", "100.00", "Books", t1);

        repository.save(plain);
        repository.save(scaled);

        List<Listing> priceAsc = repository.findByCategory("Books", SortField.PRICE, SortOrder.ASC);
        assertEquals(List.of(plain, scaled), priceAsc);
    }

    @Test
    void deletingLastListingEvictsCategoryAndUpdatesTopCategory() {
        LocalDateTime t1 = LocalDateTime.of(2019, 2, 22, 12, 34, 56);
        Listing e1 = listing(repository.nextId(), "Phone", "1000", "Electronics", t1);
        Listing s1 = listing(repository.nextId(), "Shoes", "100", "Sports", t1.plusSeconds(1));
        Listing s2 = listing(repository.nextId(), "Shirt", "20", "Sports", t1.plusSeconds(2));

        repository.save(e1);
        repository.save(s1);
        repository.save(s2);
        assertEquals(Optional.of("Sports"), repository.findTopCategory());

        assertTrue(repository.deleteById(s2.id()));
        // Tie at 1 listing each: Sports (100002) beats Electronics (100001)
        assertEquals(Optional.of("Sports"), repository.findTopCategory());
        assertEquals(1, repository.findByCategory("Sports", SortField.TIME, SortOrder.ASC).size());

        assertTrue(repository.deleteById(s1.id()));
        assertFalse(repository.categoryExists("Sports"));
        assertTrue(repository.findByCategory("Sports", SortField.TIME, SortOrder.ASC).isEmpty());
        assertEquals(Optional.of("Electronics"), repository.findTopCategory());

        assertTrue(repository.deleteById(e1.id()));
        assertFalse(repository.categoryExists("Electronics"));
        assertTrue(repository.findTopCategory().isEmpty());
    }

    @Test
    void deletingThenRecreatingInSameCategoryMaintainsConsistentIndexes() {
        LocalDateTime t1 = LocalDateTime.of(2024, 1, 1, 9, 0, 0);
        Listing first = listing(repository.nextId(), "Old Bike", "300", "Sports", t1);
        repository.save(first);
        assertTrue(repository.deleteById(first.id()));
        assertFalse(repository.categoryExists("Sports"));

        Listing second = listing(repository.nextId(), "New Bike", "450", "Sports", t1.plusSeconds(5));
        repository.save(second);

        assertTrue(repository.categoryExists("Sports"));
        assertEquals(List.of(second), repository.findByCategory("Sports", SortField.PRICE, SortOrder.ASC));
        assertEquals(Optional.of("Sports"), repository.findTopCategory());
        assertFalse(repository.deleteById(999999L));
    }

    private static Listing listing(long id, String title, String price, String category, LocalDateTime createdAt) {
        return new Listing(id, title, "desc", new BigDecimal(price), category, "user1", "user1", createdAt);
    }
}
