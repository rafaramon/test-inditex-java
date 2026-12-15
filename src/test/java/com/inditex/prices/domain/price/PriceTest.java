package com.inditex.prices.domain.price;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.inditex.prices.domain.PriceMother;
import com.inditex.prices.domain.price.exception.InvalidBrandIdException;
import com.inditex.prices.domain.price.exception.InvalidMoneyException;
import com.inditex.prices.domain.price.exception.InvalidPriceException;
import com.inditex.prices.domain.price.exception.InvalidPriceListException;
import com.inditex.prices.domain.price.exception.InvalidPriorityException;
import com.inditex.prices.domain.price.exception.InvalidProductIdException;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.Money;
import com.inditex.prices.domain.price.valueobject.PriceList;
import com.inditex.prices.domain.price.valueobject.Priority;
import com.inditex.prices.domain.price.valueobject.ProductId;
import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class PriceTest {

    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void rejectsAMissingAttribute() {
        Price price = PriceMother.basePrice();

        assertThrows(InvalidPriceException.class, () -> new Price(
                price.brandId(),
                price.productId(),
                price.priceList(),
                price.dateRange(),
                price.priority(),
                null));
    }

    @Test
    void rejectsANonPositiveBrandId() {
        assertThrows(InvalidBrandIdException.class, () -> new BrandId(0));
    }

    @Test
    void rejectsANonPositiveProductId() {
        assertThrows(InvalidProductIdException.class, () -> new ProductId(0));
    }

    @Test
    void rejectsANonPositivePriceList() {
        assertThrows(InvalidPriceListException.class, () -> new PriceList(0));
    }

    @Test
    void rejectsANegativePriority() {
        assertThrows(InvalidPriorityException.class, () -> new Priority(-1));
    }

    @Test
    void ordersPrioritiesByValue() {
        assertTrue(new Priority(1).compareTo(new Priority(0)) > 0);
    }

    @Test
    void rejectsANegativeAmount() {
        assertThrows(InvalidMoneyException.class, () -> new Money(new BigDecimal("-0.01"), EUR));
    }

    @Test
    void rejectsMoneyWithoutAmountOrCurrency() {
        assertThrows(InvalidMoneyException.class, () -> new Money(null, EUR));
        assertThrows(InvalidMoneyException.class, () -> new Money(BigDecimal.ONE, null));
    }
}
