package com.arjun.marketplace.repository;

import java.util.Comparator;

// Ranking entry for an active category used to maintain O(1) top-category reads.
record CategoryRank(String category, int count, long latestListingId) {

    static final Comparator<CategoryRank> COMPARATOR =
            Comparator.comparingInt(CategoryRank::count).reversed()
                    .thenComparing(Comparator.comparingLong(CategoryRank::latestListingId).reversed())
                    .thenComparing(Comparator.comparing(CategoryRank::category).reversed());
}
