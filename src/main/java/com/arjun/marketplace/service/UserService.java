package com.arjun.marketplace.service;

import com.arjun.marketplace.domain.User;

public interface UserService {

    void register(String username);

    User getAuthenticatedUser(String username);
}
