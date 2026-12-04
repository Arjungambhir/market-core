package com.arjun.marketplace.service;

import com.arjun.marketplace.domain.User;
import com.arjun.marketplace.exception.InvalidCommandException;
import com.arjun.marketplace.exception.UnknownUserException;
import com.arjun.marketplace.exception.UserAlreadyExistsException;
import com.arjun.marketplace.repository.UserRepository;
import java.util.Objects;

public final class DefaultUserService implements UserService {

    private final UserRepository userRepository;

    public DefaultUserService(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    @Override
    public void register(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidCommandException("username must not be blank");
        }
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException();
        }
        userRepository.save(User.of(username));
    }

    @Override
    public User getAuthenticatedUser(String username) {
        if (username == null || username.isBlank()) {
            throw new UnknownUserException();
        }
        return userRepository.findByUsername(username)
                .orElseThrow(UnknownUserException::new);
    }
}
