package com.inditex.prices.domain.price.valueobject;

import com.inditex.prices.domain.price.exception.InvalidBrandIdException;

public record BrandId(long value) {

    public BrandId {
        if (value < 1) {
            throw new InvalidBrandIdException("Brand id must be positive: " + value);
        }
    }
}
