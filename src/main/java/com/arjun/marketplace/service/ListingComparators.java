package com.arjun.marketplace.service;

import com.arjun.marketplace.domain.Listing;
import java.util.Comparator;

// Deterministic comparators for ordering listings within a category.
// Including unique listing ID guarantees a strict total order across equal timestamps or prices.
public final class ListingComparators {

    public static final Comparator<Listing> BY_TIME_ASC =
            Comparator.comparing(Listing::createdAt)
                    .thenComparingLong(Listing::id);

    public static final Comparator<Listing> BY_PRICE_ASC =
            Comparator.comparing(Listing::price)
                    .thenComparing(Listing::createdAt)
                    .thenComparingLong(Listing::id);

    private ListingComparators() {
    }
}
