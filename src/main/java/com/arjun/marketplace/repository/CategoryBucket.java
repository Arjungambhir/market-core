package com.arjun.marketplace.repository;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import com.arjun.marketplace.service.ListingComparators;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

// Maintains pre-sorted listing views for a single active category.
final class CategoryBucket {

    private final NavigableSet<Listing> byTimeAsc = new TreeSet<>(ListingComparators.BY_TIME_ASC);
    private final NavigableSet<Listing> byPriceAsc = new TreeSet<>(ListingComparators.BY_PRICE_ASC);

    void add(Listing listing) {
        byTimeAsc.add(listing);
        byPriceAsc.add(listing);
    }

    void remove(Listing listing) {
        byTimeAsc.remove(listing);
        byPriceAsc.remove(listing);
    }

    boolean isEmpty() {
        return byTimeAsc.isEmpty();
    }

    int size() {
        return byTimeAsc.size();
    }

    long latestListingId() {
        return byTimeAsc.last().id();
    }

    List<Listing> getSorted(SortField sortField, SortOrder sortOrder) {
        NavigableSet<Listing> base = switch (sortField) {
            case TIME -> byTimeAsc;
            case PRICE -> byPriceAsc;
        };
        NavigableSet<Listing> ordered = sortOrder == SortOrder.ASC ? base : base.descendingSet();
        return List.copyOf(ordered);
    }
}
