package com.arjun.marketplace.exception;

public sealed abstract class MarketplaceException extends RuntimeException
        permits UserAlreadyExistsException,
                UnknownUserException,
                ListingDoesNotExistException,
                ListingNotFoundException,
                ListingOwnerMismatchException,
                CategoryNotFoundException,
                InvalidCommandException {

    protected MarketplaceException(String message) {
        super(message);
    }
}
