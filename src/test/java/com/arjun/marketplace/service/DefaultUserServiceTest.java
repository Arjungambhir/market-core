package com.arjun.marketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.arjun.marketplace.domain.User;
import com.arjun.marketplace.exception.InvalidCommandException;
import com.arjun.marketplace.exception.UnknownUserException;
import com.arjun.marketplace.exception.UserAlreadyExistsException;
import com.arjun.marketplace.repository.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultUserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new DefaultUserService(new InMemoryUserRepository());
    }

    @Test
    void registerAndAuthenticateUserPreservesCanonicalCasing() {
        userService.register("Alice");

        User authenticated = userService.getAuthenticatedUser("aLiCe");
        assertEquals("Alice", authenticated.username());
        assertEquals("alice", authenticated.normalizedUsername());
    }

    @Test
    void registerRejectsDuplicateUsernameCaseInsensitively() {
        userService.register("user1");

        UserAlreadyExistsException exact =
                assertThrows(UserAlreadyExistsException.class, () -> userService.register("user1"));
        assertEquals("Error - user already existing", exact.getMessage());

        UserAlreadyExistsException mixedCase =
                assertThrows(UserAlreadyExistsException.class, () -> userService.register("User1"));
        assertEquals("Error - user already existing", mixedCase.getMessage());
    }

    @Test
    void registerRejectsBlankUsername() {
        assertThrows(InvalidCommandException.class, () -> userService.register("   "));
    }

    @Test
    void getAuthenticatedUserThrowsForUnknownUser() {
        UnknownUserException ex =
                assertThrows(UnknownUserException.class, () -> userService.getAuthenticatedUser("ghost"));
        assertEquals("Error - unknown user", ex.getMessage());
    }
}
