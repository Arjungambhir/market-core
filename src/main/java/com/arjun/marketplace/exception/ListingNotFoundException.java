package com.arjun.marketplace.exception;

public final class ListingNotFoundException extends MarketplaceException {
    public ListingNotFoundException() {
        super("Error - not found");
    }
}
