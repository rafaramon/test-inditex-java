package com.inditex.prices.domain.price.valueobject;

import com.inditex.prices.domain.price.exception.InvalidProductIdException;

public record ProductId(long value) {

    public ProductId {
        if (value < 1) {
            throw new InvalidProductIdException("Product id must be positive: " + value);
        }
    }
}
