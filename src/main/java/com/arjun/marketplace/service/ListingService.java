package com.arjun.marketplace.service;

import com.arjun.marketplace.domain.Listing;
import com.arjun.marketplace.domain.SortField;
import com.arjun.marketplace.domain.SortOrder;
import java.math.BigDecimal;
import java.util.List;

public interface ListingService {

    long createListing(String username, String title, String description, BigDecimal price, String category);

    void deleteListing(String username, long listingId);

    Listing getListing(String username, long listingId);

    List<Listing> getCategoryListings(String username, String category, SortField sortField, SortOrder sortOrder);

    String getTopCategory(String username);
}
