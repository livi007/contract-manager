package com.acoms.domain;

import com.acoms.audit.AuditCreatedEvent;
import com.acoms.audit.ChangeContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * JPA Entity Listener — fires automatically on Obligation INSERT and UPDATE.
 *
 * IMPORTANT: Never call a repository directly from a JPA listener inside the
 * same
 * Hibernate session — it causes ConcurrentModificationException during flush.
 *
 * Instead we publish an AuditCreatedEvent which AuditEventHandler persists
 * AFTER_COMMIT in a brand-new transaction.
 */
@Slf4j
@Component
public class ObligationAuditListener {

    // Statically injected by AuditListenerConfig @PostConstruct
    private static ApplicationEventPublisher eventPublisher;
    private static ObjectMapper objectMapper;

    public static void wire(ApplicationEventPublisher publisher, ObjectMapper mapper) {
        ObligationAuditListener.eventPublisher = publisher;
        ObligationAuditListener.objectMapper = mapper;
    }

    @PostPersist
    public void onInsert(Obligation obligation) {
        publishAudit(obligation, AuditActionType.INSERT, null);
    }

    @PreUpdate
    public void onPreUpdate(Obligation obligation) {
        Map<String, Object> snapshot = toMap(obligation);
        PreviousValueHolder.set(obligation.getId().toString(), snapshot);
    }

    @PostUpdate
    public void onPostUpdate(Obligation obligation) {
        Map<String, Object> previousValue = PreviousValueHolder.get(obligation.getId().toString());
        PreviousValueHolder.clear(obligation.getId().toString());
        publishAudit(obligation, AuditActionType.UPDATE, previousValue);
    }

    // -------------------------------------------------------------------------

    private void publishAudit(Obligation obligation, AuditActionType actionType,
            Map<String, Object> previousValue) {
        try {
            if (eventPublisher == null) {
                log.warn("AuditListener not wired — skipping audit for obligationId={}", obligation.getId());
                return;
            }
            ChangeContext.ChangeContextHolder ctx = ChangeContext.get();
            String changeReason = ctx != null ? ctx.changeReason() : "SYSTEM";
            java.util.UUID userId = ctx != null ? ctx.userId() : null;
            boolean aiGenerated = ctx == null || ctx.isAiGenerated();

            ObligationAudit audit = ObligationAudit.builder()
                    .obligationId(obligation.getId())
                    .userId(userId)
                    .changeTimestamp(OffsetDateTime.now())
                    .previousValue(previousValue)
                    .newValue(toMap(obligation))
                    .changeReason(changeReason)
                    .actionType(actionType)
                    .isAiGenerated(aiGenerated)
                    .build();

            // Publish — AuditEventHandler persists this AFTER the current transaction
            // commits
            eventPublisher.publishEvent(new AuditCreatedEvent(audit));

        } catch (Exception e) {
            log.error("Failed to publish audit event for obligationId={}", obligation.getId(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Obligation obligation) {
        return objectMapper.convertValue(obligation, Map.class);
    }
}
