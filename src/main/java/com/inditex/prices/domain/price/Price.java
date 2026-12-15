package com.inditex.prices.domain.price;

import com.inditex.prices.domain.price.exception.InvalidPriceException;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.Money;
import com.inditex.prices.domain.price.valueobject.PriceList;
import com.inditex.prices.domain.price.valueobject.Priority;
import com.inditex.prices.domain.price.valueobject.ProductId;
import com.inditex.prices.domain.shared.valueobject.DateRange;
import java.util.Objects;
import java.util.stream.Stream;

public record Price(BrandId brandId,
                    ProductId productId,
                    PriceList priceList,
                    DateRange dateRange,
                    Priority priority,
                    Money money) {

    public Price {
        if (Stream.of(brandId, productId, priceList, dateRange, priority, money).anyMatch(Objects::isNull)) {
            throw new InvalidPriceException("Every price attribute is required");
        }
    }
}
