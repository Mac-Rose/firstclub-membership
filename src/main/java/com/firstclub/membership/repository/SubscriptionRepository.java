package com.firstclub.membership.repository;

import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    @Query("SELECT s FROM Subscription s JOIN FETCH s.plan JOIN FETCH s.tier WHERE s.user.id = :userId AND s.status = :status")
    Optional<Subscription> findByUserIdAndStatus(@Param("userId") Long userId,
                                                  @Param("status") SubscriptionStatus status);

    @Query("SELECT s FROM Subscription s JOIN FETCH s.plan JOIN FETCH s.tier WHERE s.user.id = :userId")
    List<Subscription> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT s FROM Subscription s WHERE s.status = :status AND s.endDate <= :date")
    List<Subscription> findByStatusAndEndDateBefore(@Param("status") SubscriptionStatus status,
                                                     @Param("date") LocalDate date);

    @Query("SELECT s FROM Subscription s JOIN FETCH s.plan JOIN FETCH s.tier JOIN FETCH s.user WHERE s.user.id = :userId AND s.status IN :statuses")
    Optional<Subscription> findActiveOrGraceByUserId(@Param("userId") Long userId,
                                                      @Param("statuses") List<SubscriptionStatus> statuses);
}
