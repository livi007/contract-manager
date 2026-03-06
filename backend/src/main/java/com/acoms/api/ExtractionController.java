package com.acoms.api;

import com.acoms.api.dto.CreateObligationRequest;
import com.acoms.domain.Obligation;
import com.acoms.service.ObligationCreationService;
import com.acoms.service.ObligationExtractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Provides:
 * POST /obligations — Manual obligation creation
 * POST /extract — AI extraction pipeline trigger
 */
@RestController
@RequiredArgsConstructor
public class ExtractionController {

    private final ObligationCreationService creationService;
    private final ObligationExtractionService extractionService;

    /** Manual creation — is_ai_generated=false in audit log */
    @PostMapping("/obligations")
    public ResponseEntity<Obligation> create(
            @RequestBody CreateObligationRequest req,
            @RequestParam(defaultValue = "00000000-0000-0000-0000-000000000001") UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(creationService.create(req, userId));
    }

    /**
     * Trigger AI extraction pipeline.
     * Body: { "contractReference": "CONTRACT-2026-001", "text": "...raw contract
     * text..." }
     * Returns the list of obligations extracted and persisted.
     * Audit log entries will have is_ai_generated=true.
     */
    @PostMapping("/extract")
    public ResponseEntity<List<Obligation>> extract(@RequestBody Map<String, String> payload) {
        String contractRef = payload.getOrDefault("contractReference", "UNKNOWN-REF");
        String text = payload.getOrDefault("text", "");
        List<Obligation> obligations = extractionService.extractAndPersist(contractRef, text);
        return ResponseEntity.status(HttpStatus.CREATED).body(obligations);
    }
}
