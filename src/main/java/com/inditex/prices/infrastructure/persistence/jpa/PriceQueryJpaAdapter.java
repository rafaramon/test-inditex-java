package com.inditex.prices.infrastructure.persistence.jpa;

import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.Money;
import com.inditex.prices.domain.price.valueobject.PriceList;
import com.inditex.prices.domain.price.valueobject.Priority;
import com.inditex.prices.domain.price.valueobject.ProductId;
import com.inditex.prices.domain.shared.valueobject.DateRange;
import com.inditex.prices.infrastructure.persistence.jpa.entity.PriceEntity;
import com.inditex.prices.infrastructure.persistence.jpa.repository.PriceEntityRepository;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
class PriceQueryJpaAdapter implements PriceQueryRepository {

    private final PriceEntityRepository priceEntityRepository;

    PriceQueryJpaAdapter(PriceEntityRepository priceEntityRepository) {
        this.priceEntityRepository = priceEntityRepository;
    }

    @Override
    public List<Price> getValidAt(BrandId brandId, ProductId productId, LocalDateTime date) {
        return priceEntityRepository.findValidAt(brandId.value(), productId.value(), date).stream()
                .map(this::convertToPrice)
                .toList();
    }

    private Price convertToPrice(PriceEntity priceEntity) {
        return new Price(
                new BrandId(priceEntity.getBrandId()),
                new ProductId(priceEntity.getProductId()),
                new PriceList(priceEntity.getPriceList()),
                new DateRange(priceEntity.getStartDate(), priceEntity.getEndDate()),
                new Priority(priceEntity.getPriority()),
                new Money(priceEntity.getPrice(), Currency.getInstance(priceEntity.getCurrency())));
    }
}
