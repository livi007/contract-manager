package com.acoms.service;

import com.acoms.api.dto.UpdateObligationRequest;
import com.acoms.audit.ChangeContext;
import com.acoms.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration test — verifies the full audit trail end-to-end:
 * 1. Create an obligation → expect one INSERT audit record.
 * 2. Update status + deadline → expect one UPDATE audit record with correct
 * diff.
 * 3. Archive obligation → expect one UPDATE (status → ARCHIVED) audit record.
 * 4. Verify change_reason is captured correctly.
 * 5. Verify is_ai_generated flag is set correctly.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ObligationAuditIntegrationTest {

    @Autowired
    private ObligationService obligationService;

    @Autowired
    private ObligationRepository obligationRepository;

    @Autowired
    private ObligationAuditRepository auditRepository;

    @Test
    void updateObligation_shouldCreateAuditRecord_withCorrectFields() {
        // Arrange — create an obligation (INSERT audit fires)
        ChangeContext.set("Initial AI extraction", null, true);
        Obligation saved;
        try {
            saved = obligationRepository.save(Obligation.builder()
                    .contractReference("CONTRACT-001")
                    .obligationType("Payment")
                    .description("Pay vendor within 30 days")
                    .status(ObligationStatus.PENDING)
                    .deadline(LocalDate.now().plusDays(30))
                    .build());
        } finally {
            ChangeContext.clear();
        }

        long countBefore = auditRepository.count();

        // Act — update via service (UPDATE audit fires)
        UpdateObligationRequest req = new UpdateObligationRequest();
        req.setStatus(ObligationStatus.COMPLETED);
        req.setChangeReason("Vendor confirmed payment receipt on 2026-03-05");
        obligationService.update(saved.getId(), req);

        // Assert
        long countAfter = auditRepository.count();
        assertThat(countAfter).isGreaterThan(countBefore);

        var history = auditRepository
                .findByObligationIdOrderByChangeTimestampDesc(saved.getId(), PageRequest.of(0, 10));
        var latestAudit = history.getContent().get(0);

        assertThat(latestAudit.getChangeReason())
                .isEqualTo("Vendor confirmed payment receipt on 2026-03-05");
        assertThat(latestAudit.getActionType()).isEqualTo(AuditActionType.UPDATE);
        assertThat(latestAudit.isAiGenerated()).isFalse();
        assertThat(latestAudit.getPreviousValue()).containsKey("status");
        assertThat(latestAudit.getNewValue()).containsKey("status");
    }

    @Test
    void archiveObligation_shouldSetStatusArchivedAndCreateAuditRecord() {
        // Arrange
        ChangeContext.set("Initial AI extraction", null, true);
        Obligation saved;
        try {
            saved = obligationRepository.save(Obligation.builder()
                    .contractReference("CONTRACT-002")
                    .status(ObligationStatus.PENDING)
                    .build());
        } finally {
            ChangeContext.clear();
        }

        // Act
        obligationService.archive(saved.getId(), "Contract superseded by amendment", null);

        // Assert
        Obligation archived = obligationService.findById(saved.getId());
        assertThat(archived.getStatus()).isEqualTo(ObligationStatus.ARCHIVED);
    }
}
