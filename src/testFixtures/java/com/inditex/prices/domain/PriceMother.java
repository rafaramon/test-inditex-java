package com.inditex.prices.domain;

import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.Money;
import com.inditex.prices.domain.price.valueobject.PriceList;
import com.inditex.prices.domain.price.valueobject.Priority;
import com.inditex.prices.domain.price.valueobject.ProductId;
import com.inditex.prices.domain.shared.valueobject.DateRange;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

public final class PriceMother {

    public static final BrandId ZARA = new BrandId(1);
    public static final ProductId PRODUCT = new ProductId(35455);

    private PriceMother() {
    }

    public static Price basePrice() {
        return create(1, LocalDateTime.of(2020, 6, 14, 0, 0), LocalDateTime.of(2020, 12, 31, 23, 59, 59), 0, "35.50");
    }

    public static Price afternoonPromotion() {
        return create(2, LocalDateTime.of(2020, 6, 14, 15, 0), LocalDateTime.of(2020, 6, 14, 18, 30), 1, "25.45");
    }

    private static Price create(int priceList, LocalDateTime start, LocalDateTime end, int priority, String amount) {
        return new Price(ZARA, PRODUCT, new PriceList(priceList), new DateRange(start, end), new Priority(priority),
                new Money(new BigDecimal(amount), Currency.getInstance("EUR")));
    }
}
