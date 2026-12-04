package com.arjun.marketplace.domain;

import com.arjun.marketplace.exception.InvalidCommandException;

public enum SortOrder {
    ASC("asc"),
    DSC("dsc");

    private final String token;

    SortOrder(String token) {
        this.token = token;
    }

    public String token() {
        return token;
    }

    public static SortOrder fromToken(String token) {
        for (SortOrder order : values()) {
            if (order.token.equals(token)) {
                return order;
            }
        }
        throw new InvalidCommandException("unsupported sort order '" + token + "'");
    }
}
