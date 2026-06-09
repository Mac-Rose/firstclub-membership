package com.firstclub.membership.repository;

import com.firstclub.membership.domain.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository
public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {

    long countByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(o.orderValue), 0) FROM OrderRecord o " +
           "WHERE o.userId = :userId AND o.orderDate >= :since")
    BigDecimal sumOrderValueByUserIdSince(@Param("userId") Long userId,
                                          @Param("since") LocalDateTime since);

    boolean existsByExternalOrderId(String externalOrderId);
}
