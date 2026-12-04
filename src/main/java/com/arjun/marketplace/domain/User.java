package com.arjun.marketplace.domain;

import java.util.Locale;
import java.util.Objects;

public record User(String username, String normalizedUsername) {

    public User {
        Objects.requireNonNull(username);
        Objects.requireNonNull(normalizedUsername);
        username = username.trim();
        normalizedUsername = normalizedUsername.trim().toLowerCase(Locale.ROOT);
        if (username.isEmpty() || normalizedUsername.isEmpty()) {
            throw new IllegalArgumentException("username must not be blank");
        }
    }

    public static User of(String username) {
        Objects.requireNonNull(username);
        String trimmed = username.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("username must not be blank");
        }
        return new User(trimmed, trimmed.toLowerCase(Locale.ROOT));
    }
}
