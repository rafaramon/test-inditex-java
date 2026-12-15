package com.inditex.prices.application.price;

import static com.inditex.prices.domain.PriceMother.PRODUCT;
import static com.inditex.prices.domain.PriceMother.ZARA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.inditex.prices.domain.PriceMother;
import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.exception.PriceNotFoundException;
import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FindApplicablePriceTest {

    private static final LocalDateTime APPLICATION_DATE = LocalDateTime.of(2020, 6, 14, 16, 0);

    @Mock
    private PriceQueryRepository priceQueryRepository;

    @InjectMocks
    private ApplicablePriceFinder applicablePriceFinder;

    @Test
    void findsTheValidPriceWithTheHighestPriority() {
        Price promotion = PriceMother.afternoonPromotion();
        when(priceQueryRepository.getValidAt(ZARA, PRODUCT, APPLICATION_DATE))
                .thenReturn(List.of(PriceMother.basePrice(), promotion));

        assertEquals(promotion, applicablePriceFinder.find(ZARA, PRODUCT, APPLICATION_DATE));
    }

    @Test
    void findsTheOnlyValidPrice() {
        Price basePrice = PriceMother.basePrice();
        when(priceQueryRepository.getValidAt(ZARA, PRODUCT, APPLICATION_DATE)).thenReturn(List.of(basePrice));

        assertEquals(basePrice, applicablePriceFinder.find(ZARA, PRODUCT, APPLICATION_DATE));
    }

    @Test
    void throwsPriceNotFoundWhenNoPriceIsValid() {
        when(priceQueryRepository.getValidAt(ZARA, PRODUCT, APPLICATION_DATE)).thenReturn(List.of());

        PriceNotFoundException exception = assertThrows(PriceNotFoundException.class,
                () -> applicablePriceFinder.find(ZARA, PRODUCT, APPLICATION_DATE));

        assertEquals("No price found for brand 1, product 35455 at 2020-06-14T16:00", exception.getMessage());
    }
}
