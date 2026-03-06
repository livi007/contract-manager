package com.acoms.service;

import com.acoms.api.dto.CreateObligationRequest;
import com.acoms.audit.ChangeContext;
import com.acoms.domain.Obligation;
import com.acoms.domain.ObligationRepository;
import com.acoms.domain.ObligationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Handles manual creation of obligations (human-initiated, not AI pipeline).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ObligationCreationService {

    private final ObligationRepository obligationRepository;

    @Transactional
    public Obligation create(CreateObligationRequest req, UUID userId) {
        // Manual creation by a human — is_ai_generated = false
        ChangeContext.set("Manual obligation creation", userId, false);
        try {
            return obligationRepository.save(Obligation.builder()
                    .contractReference(req.getContractReference())
                    .obligationType(req.getObligationType())
                    .description(req.getDescription())
                    .deadline(req.getDeadline() != null ? LocalDate.parse(req.getDeadline()) : null)
                    .metadata(req.getMetadata())
                    .status(ObligationStatus.PENDING)
                    .build());
        } finally {
            ChangeContext.clear();
        }
    }
}
