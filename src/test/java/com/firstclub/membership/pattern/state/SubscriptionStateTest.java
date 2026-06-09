package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.entity.Plan;
import com.firstclub.membership.domain.entity.Subscription;
import com.firstclub.membership.domain.enums.PlanType;
import com.firstclub.membership.domain.enums.SubscriptionStatus;
import com.firstclub.membership.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the State Pattern — all subscription lifecycle transitions.
 */
class SubscriptionStateTest {

    private SubscriptionStateResolver resolver;
    private Plan monthlyPlan;

    @BeforeEach
    void setUp() {
        resolver = new SubscriptionStateResolver();
        monthlyPlan = Plan.builder()
                .id(1L).name("Monthly").planType(PlanType.MONTHLY)
                .price(new BigDecimal("9.99")).durationDays(30).build();
    }

    private Subscription buildSubscription(SubscriptionStatus status) {
        return Subscription.builder()
                .id(1L)
                .status(status)
                .plan(monthlyPlan)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(30))
                .autoRenew(true)
                .build();
    }

    @Nested
    @DisplayName("ActiveState")
    class ActiveStateTests {

        @Test
        @DisplayName("can cancel → CANCELLED")
        void cancel() {
            Subscription sub = buildSubscription(SubscriptionStatus.ACTIVE);
            resolver.resolve(sub.getStatus()).cancel(sub);

            assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
            assertThat(sub.getAutoRenew()).isFalse();
        }

        @Test
        @DisplayName("can expire → GRACE_PERIOD")
        void expire() {
            Subscription sub = buildSubscription(SubscriptionStatus.ACTIVE);
            resolver.resolve(sub.getStatus()).expire(sub);

            assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.GRACE_PERIOD);
        }

        @Test
        @DisplayName("can renew (extends end date)")
        void renew() {
            Subscription sub = buildSubscription(SubscriptionStatus.ACTIVE);
            LocalDate originalEnd = sub.getEndDate();

            resolver.resolve(sub.getStatus()).renew(sub, monthlyPlan);

            assertThat(sub.getEndDate()).isAfter(originalEnd);
        }

        @Test
        @DisplayName("can upgrade to a new plan")
        void upgrade() {
            Subscription sub = buildSubscription(SubscriptionStatus.ACTIVE);
            Plan yearlyPlan = Plan.builder().id(2L).name("Yearly")
                    .planType(PlanType.YEARLY).price(new BigDecimal("79.99"))
                    .durationDays(365).build();

            resolver.resolve(sub.getStatus()).upgrade(sub, yearlyPlan);

            assertThat(sub.getPlan().getName()).isEqualTo("Yearly");
        }

        @Test
        @DisplayName("cannot activate when already active")
        void activateFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.ACTIVE);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).activate(sub))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }
    }

    @Nested
    @DisplayName("GracePeriodState")
    class GracePeriodStateTests {

        @Test
        @DisplayName("can renew → ACTIVE")
        void renew() {
            Subscription sub = buildSubscription(SubscriptionStatus.GRACE_PERIOD);
            resolver.resolve(sub.getStatus()).renew(sub, monthlyPlan);

            assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        }

        @Test
        @DisplayName("can expire → EXPIRED")
        void expire() {
            Subscription sub = buildSubscription(SubscriptionStatus.GRACE_PERIOD);
            resolver.resolve(sub.getStatus()).expire(sub);

            assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
        }

        @Test
        @DisplayName("cannot upgrade during grace period")
        void upgradeFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.GRACE_PERIOD);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).upgrade(sub, monthlyPlan))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }

        @Test
        @DisplayName("cannot downgrade during grace period")
        void downgradeFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.GRACE_PERIOD);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).downgrade(sub, monthlyPlan))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }
    }

    @Nested
    @DisplayName("CancelledState")
    class CancelledStateTests {

        @Test
        @DisplayName("cannot activate")
        void activateFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.CANCELLED);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).activate(sub))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }

        @Test
        @DisplayName("cannot renew")
        void renewFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.CANCELLED);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).renew(sub, monthlyPlan))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }

        @Test
        @DisplayName("cannot cancel again")
        void cancelFails() {
            Subscription sub = buildSubscription(SubscriptionStatus.CANCELLED);

            assertThatThrownBy(() -> resolver.resolve(sub.getStatus()).cancel(sub))
                    .isInstanceOf(InvalidStateTransitionException.class);
        }
    }

    @Nested
    @DisplayName("ExpiredState")
    class ExpiredStateTests {

        @Test
        @DisplayName("all transitions are blocked")
        void allBlocked() {
            Subscription sub = buildSubscription(SubscriptionStatus.EXPIRED);
            SubscriptionState state = resolver.resolve(sub.getStatus());

            assertThatThrownBy(() -> state.activate(sub)).isInstanceOf(InvalidStateTransitionException.class);
            assertThatThrownBy(() -> state.cancel(sub)).isInstanceOf(InvalidStateTransitionException.class);
            assertThatThrownBy(() -> state.expire(sub)).isInstanceOf(InvalidStateTransitionException.class);
            assertThatThrownBy(() -> state.renew(sub, monthlyPlan)).isInstanceOf(InvalidStateTransitionException.class);
            assertThatThrownBy(() -> state.upgrade(sub, monthlyPlan)).isInstanceOf(InvalidStateTransitionException.class);
            assertThatThrownBy(() -> state.downgrade(sub, monthlyPlan)).isInstanceOf(InvalidStateTransitionException.class);
        }
    }

    @Test
    @DisplayName("SubscriptionStateResolver maps all statuses")
    void resolverMapsAllStatuses() {
        for (SubscriptionStatus status : SubscriptionStatus.values()) {
            assertThat(resolver.resolve(status)).isNotNull();
            assertThat(resolver.resolve(status).getStatus()).isEqualTo(status);
        }
    }
}
