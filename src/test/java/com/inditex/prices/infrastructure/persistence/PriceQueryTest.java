package com.inditex.prices.infrastructure.persistence;

import static com.inditex.prices.domain.PriceMother.PRODUCT;
import static com.inditex.prices.domain.PriceMother.ZARA;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.inditex.prices.domain.PriceMother;
import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.ProductId;
import com.inditex.prices.infrastructure.persistence.jpa.PersistenceJpaConfiguration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(PersistenceJpaConfiguration.class)
class PriceQueryTest {

    @Autowired
    private PriceQueryRepository priceQueryRepository;

    @Test
    void getsEveryPriceValidAtTheGivenDate() {
        var prices = priceQueryRepository.getValidAt(
                ZARA,
                PRODUCT,
                LocalDateTime.of(2020, 6, 14, 16, 0));

        assertEquals(2, prices.size());
        assertEquals(Set.of(PriceMother.basePrice(), PriceMother.afternoonPromotion()), Set.copyOf(prices));
    }

    @Test
    void includesPricesWhoseRangeStartsOrEndsAtTheGivenDate() {
        assertEquals(2, priceQueryRepository.getValidAt(
                ZARA,
                PRODUCT,
                LocalDateTime.of(2020, 6, 14, 15, 0))
                .size());
        assertEquals(2, priceQueryRepository.getValidAt(
                ZARA,
                PRODUCT,
                LocalDateTime.of(2020, 6, 14, 18, 30))
                .size());
    }

    @Test
    void getsNothingOutsideAnyRange() {
        assertEquals(List.of(), priceQueryRepository.getValidAt(
                ZARA,
                PRODUCT,
                LocalDateTime.of(2021, 1, 1, 0, 0)));
    }

    @Test
    void getsNothingForAnotherBrandOrProduct() {
        var date = LocalDateTime.of(2020, 6, 14, 10, 0);

        assertEquals(List.of(), priceQueryRepository.getValidAt(new BrandId(2), PRODUCT, date));
        assertEquals(List.of(), priceQueryRepository.getValidAt(ZARA, new ProductId(1), date));
    }

    @Test
    void mapsTheStoredRowToTheDomain() {
        assertEquals(List.of(PriceMother.basePrice()),
                priceQueryRepository.getValidAt(
                        ZARA,
                        PRODUCT,
                        LocalDateTime.of(2020, 6, 14, 10, 0)));
    }
}
