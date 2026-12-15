package com.inditex.prices.domain.price.exception;

import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.ProductId;
import java.time.LocalDateTime;

public class PriceNotFoundException extends RuntimeException {

    public PriceNotFoundException(BrandId brandId, ProductId productId, LocalDateTime applicationDate) {
        super("No price found for brand %d, product %d at %s"
                .formatted(brandId.value(), productId.value(), applicationDate));
    }
}
