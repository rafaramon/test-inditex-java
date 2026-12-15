package com.inditex.prices.domain.price.repository;

import com.inditex.prices.domain.price.Price;
import com.inditex.prices.domain.price.valueobject.BrandId;
import com.inditex.prices.domain.price.valueobject.ProductId;
import java.time.LocalDateTime;
import java.util.List;

public interface PriceQueryRepository {

    List<Price> getValidAt(BrandId brandId, ProductId productId, LocalDateTime date);
}
