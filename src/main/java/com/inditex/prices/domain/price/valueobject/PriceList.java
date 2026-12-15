package com.inditex.prices.domain.price.valueobject;

import com.inditex.prices.domain.price.exception.InvalidPriceListException;

public record PriceList(int value) {

    public PriceList {
        if (value < 1) {
            throw new InvalidPriceListException("Price list must be positive: " + value);
        }
    }
}
