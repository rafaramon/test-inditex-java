package com.inditex.prices.domain.price.valueobject;

import com.inditex.prices.domain.price.exception.InvalidMoneyException;
import java.math.BigDecimal;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) {

    public Money {
        if (amount == null || currency == null) {
            throw new InvalidMoneyException("Amount and currency are required");
        }

        if (amount.signum() < 0) {
            throw new InvalidMoneyException("Amount must not be negative: " + amount);
        }
    }
}
