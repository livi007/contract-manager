package com.acoms.config;

import com.acoms.service.ObligationExtractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Seeds sample contract obligations on startup.
 * Active ONLY when app.seed-data=true (set in application-dev.yml).
 *
 * Simulates real contracts being processed by the AI extraction pipeline
 * so the dashboard is immediately populated and auditable.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final ObligationExtractionService extractionService;

    @Value("${app.seed-data:false}")
    private boolean seedData;

    @Bean
    public ApplicationRunner seedSampleData() {
        return args -> {
            if (!seedData) {
                log.info("Data seeding disabled. Set app.seed-data=true to enable.");
                return;
            }

            log.info(">>> Seeding sample contract obligations...");

            // Contract 1 — Software Development Agreement
            extractionService.extractAndPersist(
                    "CONTRACT-2026-SDA-001",
                    "Software Development and Delivery Agreement between TechCorp Ltd and Client Corp.");

            // Contract 2 — SaaS Subscription
            extractionService.extractAndPersist(
                    "CONTRACT-2026-SAS-042",
                    "SaaS Platform Subscription Agreement including data processing and GDPR compliance terms.");

            // Contract 3 — Vendor Supply Agreement
            extractionService.extractAndPersist(
                    "CONTRACT-2026-VSA-099",
                    "Vendor Supply Agreement for hardware components with delivery milestones and payment schedules.");

            log.info(">>> Sample data seeded successfully. 12 AI-extracted obligations created.");
        };
    }
}
