package com.arjun.marketplace.exception;

public final class UserAlreadyExistsException extends MarketplaceException {
    public UserAlreadyExistsException() {
        super("Error - user already existing");
    }
}
