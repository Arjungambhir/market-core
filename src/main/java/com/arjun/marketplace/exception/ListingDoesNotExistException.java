package com.arjun.marketplace.exception;

public final class ListingDoesNotExistException extends MarketplaceException {
    public ListingDoesNotExistException() {
        super("Error - listing does not exist");
    }
}
