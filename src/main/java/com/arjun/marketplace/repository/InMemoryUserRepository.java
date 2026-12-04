package com.arjun.marketplace.repository;

import com.arjun.marketplace.domain.User;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersByNormalizedName = new HashMap<>();

    @Override
    public boolean existsByUsername(String username) {
        if (username == null) {
            return false;
        }
        return usersByNormalizedName.containsKey(normalize(username));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersByNormalizedName.get(normalize(username)));
    }

    @Override
    public User save(User user) {
        Objects.requireNonNull(user);
        usersByNormalizedName.put(user.normalizedUsername(), user);
        return user;
    }

    private static String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
