package com.arjun.marketplace.exception;

public final class UnknownUserException extends MarketplaceException {
    public UnknownUserException() {
        super("Error - unknown user");
    }
}
