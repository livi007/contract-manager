package com.acoms.service;

import com.acoms.api.dto.AuditRecordResponse;
import com.acoms.api.dto.UpdateObligationRequest;
import com.acoms.audit.ChangeContext;
import com.acoms.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ObligationService {

    private final ObligationRepository obligationRepository;
    private final ObligationAuditRepository auditRepository;

    @Transactional(readOnly = true)
    public Page<Obligation> findAll(Pageable pageable) {
        return obligationRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Obligation findById(UUID id) {
        return obligationRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Obligation not found: " + id));
    }

    /**
     * Apply a partial update to an obligation.
     * Sets ChangeContext so the audit listener captures who changed what and why.
     */
    @Transactional
    public Obligation update(UUID id, UpdateObligationRequest req) {
        Obligation obligation = findById(id);

        // Set audit context — this is read by ObligationAuditListener
        ChangeContext.set(req.getChangeReason(), req.getUserId(), false);

        try {
            if (req.getStatus() != null)
                obligation.setStatus(req.getStatus());
            if (req.getDeadline() != null)
                obligation.setDeadline(req.getDeadline());
            if (req.getDescription() != null)
                obligation.setDescription(req.getDescription());
            if (req.getMetadata() != null)
                obligation.setMetadata(req.getMetadata());

            return obligationRepository.save(obligation);
        } finally {
            // Always clear — prevents context leaking to subsequent requests
            ChangeContext.clear();
        }
    }

    /**
     * Soft-delete: marks the obligation as ARCHIVED instead of deleting.
     * Creates a DELETE audit entry with the provided reason.
     */
    @Transactional
    public void archive(UUID id, String changeReason, UUID userId) {
        Obligation obligation = findById(id);
        ChangeContext.set(changeReason, userId, false);
        try {
            obligation.setStatus(ObligationStatus.ARCHIVED);
            obligationRepository.save(obligation);
        } finally {
            ChangeContext.clear();
        }
    }

    // ---- Audit queries ----

    @Transactional(readOnly = true)
    public Page<AuditRecordResponse> getAuditHistory(UUID obligationId, Pageable pageable) {
        return auditRepository
                .findByObligationIdOrderByChangeTimestampDesc(obligationId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AuditRecordResponse> getRecentGlobalAudit(Pageable pageable) {
        return auditRepository.findAllByOrderByChangeTimestampDesc(pageable)
                .map(this::toResponse);
    }

    // ---- Mapping ----

    private AuditRecordResponse toResponse(ObligationAudit a) {
        return AuditRecordResponse.builder()
                .id(a.getId())
                .obligationId(a.getObligationId())
                .userId(a.getUserId())
                .changeTimestamp(a.getChangeTimestamp())
                .previousValue(a.getPreviousValue())
                .newValue(a.getNewValue())
                .changeReason(a.getChangeReason())
                .actionType(a.getActionType())
                .isAiGenerated(a.isAiGenerated())
                .build();
    }
}
