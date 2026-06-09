package com.firstclub.membership.config;

import com.firstclub.membership.domain.entity.*;
import com.firstclub.membership.domain.enums.BenefitType;
import com.firstclub.membership.domain.enums.PlanType;
import com.firstclub.membership.domain.enums.TierLevel;
import com.firstclub.membership.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Seeds the database with initial plans, tiers, benefits, tier-benefit mappings,
 * and demo users for a fully functional demo out of the box.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PlanRepository planRepository;
    private final TierRepository tierRepository;
    private final BenefitRepository benefitRepository;
    private final TierBenefitRepository tierBenefitRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (planRepository.count() > 0) {
            log.info("Database already seeded — skipping initialisation");
            return;
        }

        log.info("═══════════════════════════════════════════════════════");
        log.info("  Seeding FirstClub Membership demo data…");
        log.info("═══════════════════════════════════════════════════════");

        // ── Plans ─────────────────────────────────────────────────────
        Plan monthly = planRepository.save(Plan.builder()
                .name("Monthly Plan").planType(PlanType.MONTHLY)
                .price(new BigDecimal("9.99")).durationDays(30)
                .description("Billed every month").active(true).build());

        Plan quarterly = planRepository.save(Plan.builder()
                .name("Quarterly Plan").planType(PlanType.QUARTERLY)
                .price(new BigDecimal("24.99")).durationDays(90)
                .description("Billed every 3 months — save 17%").active(true).build());

        Plan yearly = planRepository.save(Plan.builder()
                .name("Yearly Plan").planType(PlanType.YEARLY)
                .price(new BigDecimal("79.99")).durationDays(365)
                .description("Billed annually — save 33%").active(true).build());

        log.info("  ✓ Created {} plans", planRepository.count());

        // ── Tiers ─────────────────────────────────────────────────────
        Tier silver = tierRepository.save(Tier.builder()
                .name("Silver").tierLevel(TierLevel.SILVER).priority(1)
                .minOrderCount(0).minMonthlyOrderValue(BigDecimal.ZERO)
                .cohortQualifications("STANDARD,PREMIUM,VIP,EARLY_ADOPTER")
                .description("Entry tier for all members").build());

        Tier gold = tierRepository.save(Tier.builder()
                .name("Gold").tierLevel(TierLevel.GOLD).priority(2)
                .minOrderCount(10).minMonthlyOrderValue(new BigDecimal("500.00"))
                .cohortQualifications("PREMIUM,VIP")
                .description("Unlocked with 10+ orders or $500+/month spend").build());

        Tier platinum = tierRepository.save(Tier.builder()
                .name("Platinum").tierLevel(TierLevel.PLATINUM).priority(3)
                .minOrderCount(25).minMonthlyOrderValue(new BigDecimal("1500.00"))
                .cohortQualifications("VIP")
                .description("Elite tier for top members").build());

        log.info("  ✓ Created {} tiers", tierRepository.count());

        // ── Benefits ──────────────────────────────────────────────────
        Benefit freeDelivery = benefitRepository.save(Benefit.builder()
                .name("Free Delivery").benefitType(BenefitType.FREE_DELIVERY)
                .description("Free shipping on all orders").build());

        Benefit discount = benefitRepository.save(Benefit.builder()
                .name("Percentage Discount").benefitType(BenefitType.PERCENTAGE_DISCOUNT)
                .description("Percentage off on every purchase").build());

        Benefit earlyAccess = benefitRepository.save(Benefit.builder()
                .name("Early Access").benefitType(BenefitType.EARLY_ACCESS)
                .description("Early access to new products and sales").build());

        Benefit prioritySupport = benefitRepository.save(Benefit.builder()
                .name("Priority Support").benefitType(BenefitType.PRIORITY_SUPPORT)
                .description("Dedicated priority customer support").build());

        log.info("  ✓ Created {} benefits", benefitRepository.count());

        // ── Tier ↔ Benefit mappings (configurable values) ─────────────
        // Silver: free delivery on orders > $50, 5% discount
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(silver).benefit(freeDelivery).configValue("orders_above_50").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(silver).benefit(discount).configValue("5").build());

        // Gold: free delivery always, 10% discount, priority support
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(gold).benefit(freeDelivery).configValue("always").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(gold).benefit(discount).configValue("10").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(gold).benefit(prioritySupport).configValue("business_hours").build());

        // Platinum: free delivery always, 15% discount, early access 48h, 24/7 priority support
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(platinum).benefit(freeDelivery).configValue("always").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(platinum).benefit(discount).configValue("15").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(platinum).benefit(earlyAccess).configValue("48h").build());
        tierBenefitRepository.save(TierBenefit.builder()
                .tier(platinum).benefit(prioritySupport).configValue("24x7").build());

        log.info("  ✓ Created {} tier-benefit mappings", tierBenefitRepository.count());

        // ── Demo Users ────────────────────────────────────────────────
        userRepository.save(User.builder()
                .name("Alice Johnson").email("alice@example.com").cohort("STANDARD").build());
        userRepository.save(User.builder()
                .name("Bob Smith").email("bob@example.com").cohort("PREMIUM").build());
        userRepository.save(User.builder()
                .name("Charlie VIP").email("charlie@example.com").cohort("VIP").build());

        log.info("  ✓ Created {} demo users", userRepository.count());
        log.info("═══════════════════════════════════════════════════════");
        log.info("  Demo data seeding complete!  Server is ready.");
        log.info("═══════════════════════════════════════════════════════");
    }
}
