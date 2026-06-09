package com.firstclub.membership.pattern.observer;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.TierUpgradeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete Observer — grants early-access privileges when a user
 * reaches Platinum tier.
 */
@Slf4j
@Component
public class EarlyAccessObserver implements TierChangeObserver {

    @Override
    public void onTierChange(TierUpgradeEvent event) {
        if (event.getNewTier() == TierLevel.PLATINUM) {
            log.info("🚀 [EarlyAccessObserver] Granting early access to user {} — Platinum tier!",
                     event.getUserId());
            // In production: featureFlagService.enable(userId, "early_access")
        } else if (event.getPreviousTier() == TierLevel.PLATINUM) {
            log.info("🚀 [EarlyAccessObserver] Revoking early access for user {} — " +
                     "no longer Platinum", event.getUserId());
        }
    }
}
