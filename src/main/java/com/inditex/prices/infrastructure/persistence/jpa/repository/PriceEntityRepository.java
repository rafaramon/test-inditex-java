package com.inditex.prices.infrastructure.persistence.jpa.repository;

import com.inditex.prices.infrastructure.persistence.jpa.entity.PriceEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PriceEntityRepository extends JpaRepository<PriceEntity, Long> {

    @Query("""
            SELECT p FROM PriceEntity p
            WHERE p.brandId = :brandId
              AND p.productId = :productId
              AND :date BETWEEN p.startDate AND p.endDate
            """)
    List<PriceEntity> findValidAt(long brandId, long productId, LocalDateTime date);
}
