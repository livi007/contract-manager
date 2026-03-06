package com.acoms.audit;

import com.acoms.domain.ObligationAuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Listens for AuditCreatedEvent AFTER the originating transaction has
 * committed,
 * then persists the audit record in a fresh transaction.
 *
 * This is the correct pattern for writing from JPA entity listeners without
 * triggering a ConcurrentModificationException inside Hibernate's flush cycle.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventHandler {

    private final ObligationAuditRepository auditRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onAuditCreated(AuditCreatedEvent event) {
        try {
            auditRepository.save(event.audit());
            log.debug("Audit record persisted: obligationId={} action={}",
                    event.audit().getObligationId(), event.audit().getActionType());
        } catch (Exception e) {
            log.error("Failed to persist audit record after commit: obligationId={}",
                    event.audit().getObligationId(), e);
        }
    }
}
