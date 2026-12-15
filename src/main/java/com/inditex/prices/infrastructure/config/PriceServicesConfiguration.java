package com.inditex.prices.infrastructure.config;

import com.inditex.prices.application.price.ApplicablePriceFinder;
import com.inditex.prices.domain.price.repository.PriceQueryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class PriceServicesConfiguration {

    @Bean
    ApplicablePriceFinder applicablePriceFinder(PriceQueryRepository priceQueryRepository) {
        return new ApplicablePriceFinder(priceQueryRepository);
    }
}
