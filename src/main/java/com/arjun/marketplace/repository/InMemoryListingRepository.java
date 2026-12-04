package com.arjun.marketplace.repository;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicLong;

public final class InMemoryListingRepository implements ListingRepository {

    private static final long INITIAL_SEQUENCE = 100_000L;

    private final AtomicLong idGenerator = new AtomicLong(INITIAL_SEQUENCE);
    private final Map<Long, Listing> listingsById = new HashMap<>();
    private final Map<String, CategoryBucket> bucketsByCategory = new HashMap<>();
    private final NavigableSet<CategoryRank> rankedCategories = new TreeSet<>(CategoryRank.COMPARATOR);
    private final Map<String, CategoryRank> rankByCategory = new HashMap<>();
    private String cachedTopCategory;

    @Override
    public long nextId() {
        return idGenerator.incrementAndGet();
    }

    @Override
    public Listing save(Listing listing) {
        Objects.requireNonNull(listing);
        if (listingsById.containsKey(listing.id())) {
            throw new IllegalArgumentException("Listing already exists with id: " + listing.id());
        }

        listingsById.put(listing.id(), listing);

        String category = listing.category();
        CategoryBucket bucket = bucketsByCategory.computeIfAbsent(category, ignored -> new CategoryBucket());
        bucket.add(listing);

        refreshCategoryRank(category, bucket);
        return listing;
    }

    @Override
    public Optional<Listing> findById(long listingId) {
        return Optional.ofNullable(listingsById.get(listingId));
    }

    @Override
    public boolean deleteById(long listingId) {
        Listing removed = listingsById.remove(listingId);
        if (removed == null) {
            return false;
        }

        String category = removed.category();
        CategoryBucket bucket = bucketsByCategory.get(category);
        if (bucket != null) {
            bucket.remove(removed);
            refreshCategoryRank(category, bucket);
        }
        return true;
    }

    @Override
    public List<Listing> findByCategory(String category, SortField sortField, SortOrder sortOrder) {
        CategoryBucket bucket = bucketsByCategory.get(category);
        if (bucket == null || bucket.isEmpty()) {
            return List.of();
        }
        return bucket.getSorted(sortField, sortOrder);
    }

    @Override
    public boolean categoryExists(String category) {
        if (category == null) {
            return false;
        }
        CategoryBucket bucket = bucketsByCategory.get(category);
        return bucket != null && !bucket.isEmpty();
    }

    @Override
    public Optional<String> findTopCategory() {
        return Optional.ofNullable(cachedTopCategory);
    }

    private void refreshCategoryRank(String category, CategoryBucket bucket) {
        CategoryRank previous = rankByCategory.remove(category);
        if (previous != null) {
            rankedCategories.remove(previous);
        }

        if (bucket.isEmpty()) {
            bucketsByCategory.remove(category);
        } else {
            CategoryRank updated = new CategoryRank(category, bucket.size(), bucket.latestListingId());
            rankByCategory.put(category, updated);
            rankedCategories.add(updated);
        }

        cachedTopCategory = rankedCategories.isEmpty() ? null : rankedCategories.first().category();
    }
}
