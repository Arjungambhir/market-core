package com.arjun.marketplace.repository;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import java.util.List;
import java.util.Optional;

public interface ListingRepository {

    long nextId();

    Listing save(Listing listing);

    Optional<Listing> findById(long listingId);

    boolean deleteById(long listingId);

    List<Listing> findByCategory(String category, SortField sortField, SortOrder sortOrder);

    boolean categoryExists(String category);

    Optional<String> findTopCategory();
}
