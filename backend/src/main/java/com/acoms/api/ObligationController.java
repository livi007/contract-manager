package com.acoms.api;

import com.acoms.api.dto.AuditRecordResponse;
import com.acoms.api.dto.UpdateObligationRequest;
import com.acoms.domain.Obligation;
import com.acoms.service.ObligationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Obligations and their Audit History.
 * Base URL (from application.yml): /api/v1/obligations
 */
@RestController
@RequestMapping("/obligations")
@RequiredArgsConstructor
public class ObligationController {

    private final ObligationService obligationService;

    // ---- Obligation CRUD ----

    @GetMapping
    public Page<Obligation> getAll(
            @PageableDefault(size = 20, sort = "deadline") Pageable pageable) {
        return obligationService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Obligation> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(obligationService.findById(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Obligation> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateObligationRequest request) {
        return ResponseEntity.ok(obligationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(
            @PathVariable UUID id,
            @RequestParam String changeReason,
            @RequestParam UUID userId) {
        obligationService.archive(id, changeReason, userId);
        return ResponseEntity.noContent().build();
    }

    // ---- Audit Trail ----

    /**
     * GET /api/v1/obligations/{id}/audit?page=0&size=10
     * Returns paginated audit history for a specific obligation, latest-first.
     */
    @GetMapping("/{id}/audit")
    public Page<AuditRecordResponse> getAuditHistory(
            @PathVariable UUID id,
            @PageableDefault(size = 10) Pageable pageable) {
        return obligationService.getAuditHistory(id, pageable);
    }

    /**
     * GET /api/v1/audit/recent?size=20
     * Returns recent audit events across all obligations.
     */
    @GetMapping("/audit/recent")
    public Page<AuditRecordResponse> getRecentAudit(
            @PageableDefault(size = 20) Pageable pageable) {
        return obligationService.getRecentGlobalAudit(pageable);
    }
}
