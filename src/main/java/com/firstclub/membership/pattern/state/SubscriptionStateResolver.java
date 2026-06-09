package com.firstclub.membership.pattern.state;

import com.firstclub.membership.domain.enums.SubscriptionStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resolves the correct {@link SubscriptionState} singleton for a given
 * {@link SubscriptionStatus} enum value.
 * <p>
 * Acts as a registry / factory for state objects, keeping them stateless
 * and shareable across all subscriptions.
 */
@Component
public class SubscriptionStateResolver {

    private final Map<SubscriptionStatus, SubscriptionState> stateMap;

    public SubscriptionStateResolver() {
        stateMap = new EnumMap<>(SubscriptionStatus.class);
        stateMap.put(SubscriptionStatus.ACTIVE, new ActiveState());
        stateMap.put(SubscriptionStatus.GRACE_PERIOD, new GracePeriodState());
        stateMap.put(SubscriptionStatus.CANCELLED, new CancelledState());
        stateMap.put(SubscriptionStatus.EXPIRED, new ExpiredState());
    }

    /**
     * Returns the state handler for the given status.
     *
     * @throws IllegalArgumentException if the status is not mapped
     */
    public SubscriptionState resolve(SubscriptionStatus status) {
        SubscriptionState state = stateMap.get(status);
        if (state == null) {
            throw new IllegalArgumentException("No state handler for status: " + status);
        }
        return state;
    }
}
