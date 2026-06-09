package com.firstclub.membership.pattern.observer;

import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.domain.event.TierUpgradeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete Observer — enables priority support when a user reaches
 * Gold or Platinum tier.
 */
@Slf4j
@Component
public class PrioritySupportObserver implements TierChangeObserver {

    @Override
    public void onTierChange(TierUpgradeEvent event) {
        if (event.getNewTier().getRank() >= TierLevel.GOLD.getRank()) {
            log.info("🎖️ [PrioritySupportObserver] Enabling priority support for user {} — tier: {}",
                     event.getUserId(), event.getNewTier());
            // In production: supportService.enablePriority(userId)
        } else {
            log.info("🎖️ [PrioritySupportObserver] User {} downgraded below Gold — " +
                     "disabling priority support", event.getUserId());
            // In production: supportService.disablePriority(userId)
        }
    }
}
