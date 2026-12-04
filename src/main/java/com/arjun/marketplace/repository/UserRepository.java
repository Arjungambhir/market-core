package com.arjun.marketplace.repository;

import com.arjun.marketplace.domain.User;
import java.util.Optional;

public interface UserRepository {

    boolean existsByUsername(String username);

    Optional<User> findByUsername(String username);

    User save(User user);
}
