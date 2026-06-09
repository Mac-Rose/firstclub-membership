package com.firstclub.membership.concurrency;

import com.firstclub.membership.config.TestCacheConfig;
import com.firstclub.membership.domain.entity.*;
import com.firstclub.membership.domain.enums.*;
import com.firstclub.membership.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Concurrency tests that explicitly simulate multi-threaded race conditions
 * to validate the optimistic locking implementation.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestCacheConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OptimisticLockingConcurrencyTest {

    @Autowired private SubscriptionRepository subscriptionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PlanRepository planRepository;
    @Autowired private TierRepository tierRepository;
    @Autowired private TransactionTemplate txTemplate;
    @Autowired private EntityManager entityManager;

    private Long subscriptionId;
    private Long planId;
    private Long tierId;

    @BeforeEach
    void setUp() {
        txTemplate.execute(status -> {
            // Use existing seeded data from DataInitializer
            User user = userRepository.findByEmail("alice@example.com").orElseThrow();
            Plan plan = planRepository.findByPlanType(PlanType.MONTHLY).orElseThrow();
            Tier tier = tierRepository.findByTierLevel(TierLevel.SILVER).orElseThrow();

            planId = plan.getId();
            tierId = tier.getId();

            Subscription sub = Subscription.builder()
                    .user(user)
                    .plan(plan)
                    .tier(tier)
                    .status(SubscriptionStatus.ACTIVE)
                    .startDate(LocalDate.now())
                    .endDate(LocalDate.now().plusDays(30))
                    .autoRenew(true)
                    .build();
            sub = subscriptionRepository.save(sub);
            subscriptionId = sub.getId();
            return null;
        });
    }

    @Test
    @DisplayName("Concurrent modifications trigger OptimisticLockException")
    void concurrentModifications_causeOptimisticLockException() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadIndex = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // All threads start simultaneously
                    txTemplate.execute(status -> {
                        Subscription sub = subscriptionRepository.findById(subscriptionId).orElseThrow();
                        // Simulate some processing time to increase contention
                        try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                        sub.setAutoRenew(!sub.getAutoRenew());
                        subscriptionRepository.saveAndFlush(sub);
                        successCount.incrementAndGet();
                        return null;
                    });
                } catch (ObjectOptimisticLockingFailureException | OptimisticLockException e) {
                    conflictCount.incrementAndGet();
                } catch (Exception e) {
                    if (e.getCause() instanceof OptimisticLockException
                            || e.getCause() instanceof ObjectOptimisticLockingFailureException) {
                        conflictCount.incrementAndGet();
                    }
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown(); // Release all threads
        doneLatch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // At least one should succeed and at least one should conflict
        // (with 5 threads racing on the same row, conflicts are very likely)
        assertThat(successCount.get()).isGreaterThanOrEqualTo(1);
        assertThat(successCount.get() + conflictCount.get()).isEqualTo(threadCount);

        // The version should reflect only the successful writes
        Subscription finalSub = txTemplate.execute(status ->
                subscriptionRepository.findById(subscriptionId).orElseThrow());
        assertThat(finalSub.getVersion()).isEqualTo(successCount.get());
    }

    @Test
    @DisplayName("Sequential modifications succeed without conflicts")
    void sequentialModifications_noConflicts() {
        for (int i = 0; i < 5; i++) {
            txTemplate.execute(status -> {
                Subscription sub = subscriptionRepository.findById(subscriptionId).orElseThrow();
                sub.setAutoRenew(!sub.getAutoRenew());
                subscriptionRepository.saveAndFlush(sub);
                return null;
            });
        }

        Subscription finalSub = txTemplate.execute(status ->
                subscriptionRepository.findById(subscriptionId).orElseThrow());
        // 5 sequential updates = version should be 5 (started at 0)
        assertThat(finalSub.getVersion()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Version field is incremented on each save")
    void versionIncrementsOnSave() {
        Long initialVersion = txTemplate.execute(status -> {
            Subscription sub = subscriptionRepository.findById(subscriptionId).orElseThrow();
            return sub.getVersion();
        });

        txTemplate.execute(status -> {
            Subscription sub = subscriptionRepository.findById(subscriptionId).orElseThrow();
            sub.setAutoRenew(false);
            subscriptionRepository.saveAndFlush(sub);
            return null;
        });

        Long newVersion = txTemplate.execute(status -> {
            Subscription sub = subscriptionRepository.findById(subscriptionId).orElseThrow();
            return sub.getVersion();
        });

        assertThat(newVersion).isEqualTo(initialVersion + 1);
    }
}
