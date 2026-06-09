package com.firstclub.membership.domain.event;

import com.firstclub.membership.domain.enums.TierLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Domain event raised when a user's tier changes.
 * Consumed by Observer pattern observers (e.g., email, priority-support notifications).
 */
@Getter
@AllArgsConstructor
public class TierUpgradeEvent {

    private final Long userId;
    private final TierLevel previousTier;
    private final TierLevel newTier;
}
