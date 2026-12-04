package com.arjun.marketplace.exception;

public final class ListingOwnerMismatchException extends MarketplaceException {
    public ListingOwnerMismatchException() {
        super("Error - listing owner mismatch");
    }
}
