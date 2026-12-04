package com.arjun.marketplace.cli;

import com.arjun.marketplace.domain.Listing;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class OutputFormatter {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String formatListing(Listing listing) {
        return String.join("|",
                listing.title(),
                listing.description(),
                listing.price().stripTrailingZeros().toPlainString(),
                TIMESTAMP_FORMAT.format(listing.createdAt()),
                listing.category(),
                listing.sellerUsername());
    }

    public List<String> formatListings(List<Listing> listings) {
        return listings.stream()
                .map(this::formatListing)
                .toList();
    }
}
