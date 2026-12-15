package com.inditex.prices.infrastructure.persistence.jpa;

import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import com.inditex.prices.infrastructure.persistence.jpa.repository.PriceEntityRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PersistenceJpaConfiguration {

    @Bean
    PriceQueryRepository priceQueryRepository(PriceEntityRepository priceEntityRepository) {
        return new PriceQueryJpaAdapter(priceEntityRepository);
    }
}
