package com.inditex.prices.application.price;

import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.exception.PriceNotFoundException;
import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.ProductId;
import java.time.LocalDateTime;
import java.util.Comparator;

public class ApplicablePriceFinder {

    private final PriceQueryRepository priceQueryRepository;

    public ApplicablePriceFinder(PriceQueryRepository priceQueryRepository) {
        this.priceQueryRepository = priceQueryRepository;
    }

    public Price find(BrandId brandId, ProductId productId, LocalDateTime applicationDate) {
        return priceQueryRepository
                .getValidAt(brandId, productId, applicationDate)
                .stream()
                .max(Comparator.comparing(Price::priority))
                .orElseThrow(() -> new PriceNotFoundException(brandId, productId, applicationDate));
    }
}
