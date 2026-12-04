package com.arjun.marketplace.exception;

public final class InvalidCommandException extends MarketplaceException {
    public InvalidCommandException(String detail) {
        super("Error - invalid command: " + detail);
    }
}
