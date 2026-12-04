package com.arjun.marketplace.domain;

import com.arjun.marketplace.exception.InvalidCommandException;

public enum SortField {
    PRICE("sort_price"),
    TIME("sort_time");

    private final String token;

    SortField(String token) {
        this.token = token;
    }

    public String token() {
        return token;
    }

    public static SortField fromToken(String token) {
        for (SortField field : values()) {
            if (field.token.equals(token)) {
                return field;
            }
        }
        throw new InvalidCommandException("unsupported sort field '" + token + "'");
    }
}
