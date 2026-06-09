package com.firstclub.membership.repository;

import com.firstclub.membership.domain.entity.TierBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TierBenefitRepository extends JpaRepository<TierBenefit, Long> {

    @Query("SELECT tb FROM TierBenefit tb JOIN FETCH tb.benefit WHERE tb.tier.id = :tierId")
    List<TierBenefit> findByTierIdWithBenefit(@Param("tierId") Long tierId);

    @Query("SELECT tb FROM TierBenefit tb JOIN FETCH tb.benefit JOIN FETCH tb.tier")
    List<TierBenefit> findAllWithDetails();
}
