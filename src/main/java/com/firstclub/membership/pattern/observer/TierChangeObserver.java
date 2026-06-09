package com.firstclub.membership.pattern.observer;

import com.firstclub.membership.domain.event.TierUpgradeEvent;

/**
 * <strong>Observer Pattern</strong> — receives notifications when a
 * user's membership tier changes.
 * <p>
 * Implementations are automatically discovered by Spring and registered
 * with the {@link TierChangeNotifier} subject.
 */
public interface TierChangeObserver {

    /**
     * Called when a user's tier changes.
     *
     * @param event details of the tier change
     */
    void onTierChange(TierUpgradeEvent event);
}
