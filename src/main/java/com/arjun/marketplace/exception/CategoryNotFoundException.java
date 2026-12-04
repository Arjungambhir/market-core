package com.arjun.marketplace.exception;

public final class CategoryNotFoundException extends MarketplaceException {
    public CategoryNotFoundException() {
        super("Error - category not found");
    }
}
