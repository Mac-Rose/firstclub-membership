package com.firstclub.membership.repository;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.enums.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {

    List<Plan> findByActiveTrue();

    Optional<Plan> findByPlanType(PlanType planType);
}
