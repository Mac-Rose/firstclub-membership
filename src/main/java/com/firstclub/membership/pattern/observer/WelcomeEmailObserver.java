package com.firstclub.membership.pattern.observer;

import com.firstclub.membership.domain.event.TierUpgradeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Concrete Observer — sends a welcome/upgrade email when a user's tier changes.
 * <p>
 * In production this would delegate to an email service (e.g., SendGrid, SES).
 * Here it logs the action for demo purposes.
 */
@Slf4j
@Component
public class WelcomeEmailObserver implements TierChangeObserver {

    @Override
    public void onTierChange(TierUpgradeEvent event) {
        log.info("📧 [WelcomeEmailObserver] Sending tier-change email to user {} — " +
                 "Welcome to {} tier! (was {})",
                 event.getUserId(), event.getNewTier(), event.getPreviousTier());
        // In production: emailService.send(userId, template, params)
    }
}
