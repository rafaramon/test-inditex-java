package com.inditex.prices.infrastructure.rest.dto;

import com.inditex.prices.domain.price.Price;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceResponse(
        long productId,
        long brandId,
        int priceList,
        LocalDateTime startDate,
        LocalDateTime endDate,
        BigDecimal price,
        String currency) {

    public static PriceResponse fromPrice(Price price) {
        return new PriceResponse(
                price.productId().value(),
                price.brandId().value(),
                price.priceList().value(),
                price.dateRange().start(),
                price.dateRange().end(),
                price.money().amount(),
                price.money().currency().getCurrencyCode());
    }
}
