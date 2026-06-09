package com.firstclub.membership.pattern.observer;

import com.firstclub.membership.domain.event.TierUpgradeEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * <strong>Observer Pattern — Subject</strong>.
 * <p>
 * Maintains a list of {@link TierChangeObserver}s and notifies all of them
 * when a tier change occurs.  Observers are auto-registered via Spring DI.
 * <p>
 * Uses {@link CopyOnWriteArrayList} for thread-safe iteration during
 * concurrent notifications.
 */
@Slf4j
@Component
public class TierChangeNotifier {

    private final CopyOnWriteArrayList<TierChangeObserver> observers;

    /**
     * Spring injects all beans implementing {@link TierChangeObserver}.
     */
    public TierChangeNotifier(List<TierChangeObserver> observers) {
        this.observers = new CopyOnWriteArrayList<>(observers);
        log.info("TierChangeNotifier initialised with {} observers: {}",
                 observers.size(),
                 observers.stream().map(o -> o.getClass().getSimpleName()).toList());
    }

    /** Register an observer at runtime. */
    public void addObserver(TierChangeObserver observer) {
        observers.addIfAbsent(observer);
    }

    /** Remove an observer at runtime. */
    public void removeObserver(TierChangeObserver observer) {
        observers.remove(observer);
    }

    /** Notify all registered observers of a tier change. */
    public void notifyObservers(TierUpgradeEvent event) {
        log.info("Notifying {} observers of tier change for user {}: {} → {}",
                 observers.size(), event.getUserId(), event.getPreviousTier(), event.getNewTier());
        for (TierChangeObserver observer : observers) {
            try {
                observer.onTierChange(event);
            } catch (Exception e) {
                log.error("Observer {} failed: {}", observer.getClass().getSimpleName(), e.getMessage(), e);
            }
        }
    }
}
