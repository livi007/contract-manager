package com.acoms.config;

import com.acoms.domain.ObligationAuditListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the Spring ApplicationEventPublisher and ObjectMapper into the
 * JPA-instantiated ObligationAuditListener via static setters.
 *
 * This is the standard pattern for Spring + JPA EntityListeners coexistence:
 * JPA creates its own listener instance (bypassing Spring DI), so we
 * pre-populate the static fields before the first entity save.
 */
@Configuration
@RequiredArgsConstructor
public class AuditListenerConfig {

    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @PostConstruct
    public void wireAuditListener() {
        ObligationAuditListener.wire(eventPublisher, objectMapper);
    }
}
