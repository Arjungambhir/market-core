package com.arjun.marketplace.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

public record Listing(
        long id,
        String title,
        String description,
        BigDecimal price,
        String category,
        String sellerUsername,
        String sellerNormalizedUsername,
        LocalDateTime createdAt) {

    public Listing {
        if (id <= 0) {
            throw new IllegalArgumentException("listing id must be positive");
        }
        Objects.requireNonNull(title);
        Objects.requireNonNull(description);
        Objects.requireNonNull(price);
        Objects.requireNonNull(category);
        Objects.requireNonNull(sellerUsername);
        Objects.requireNonNull(sellerNormalizedUsername);
        Objects.requireNonNull(createdAt);

        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
        if (category.isBlank()) {
            throw new IllegalArgumentException("category must not be blank");
        }
        if (sellerUsername.isBlank()) {
            throw new IllegalArgumentException("sellerUsername must not be blank");
        }
        sellerNormalizedUsername = sellerNormalizedUsername.toLowerCase(Locale.ROOT);
    }

    public boolean isOwnedBy(User user) {
        return user != null && this.sellerNormalizedUsername.equals(user.normalizedUsername());
    }
}
