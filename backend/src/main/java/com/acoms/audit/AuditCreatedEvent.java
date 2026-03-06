package com.acoms.audit;

import com.acoms.domain.ObligationAudit;

/**
 * Spring application event carrying an ObligationAudit payload.
 * Published by ObligationAuditListener after each JPA lifecycle event.
 * Consumed by AuditEventHandler which persists it AFTER_COMMIT,
 * avoiding ConcurrentModificationException from writing inside Hibernate's
 * flush.
 */
public record AuditCreatedEvent(ObligationAudit audit) {
}
