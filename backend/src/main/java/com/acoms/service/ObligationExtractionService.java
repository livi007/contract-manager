package com.acoms.service;

import com.acoms.audit.ChangeContext;
import com.acoms.domain.Obligation;
import com.acoms.domain.ObligationRepository;
import com.acoms.domain.ObligationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulates an AI NLP extraction pipeline that:
 * 1. "Reads" a contract text
 * 2. Extracts structured obligation objects
 * 3. Persists them with is_ai_generated = TRUE in the audit log
 *
 * In production, replace extractFromText() with a call to your LLM/NLP service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ObligationExtractionService {

    private final ObligationRepository obligationRepository;

    /**
     * Simulated AI extraction from a contract reference + raw text.
     * Returns the list of newly created obligations.
     */
    @Transactional
    public List<Obligation> extractAndPersist(String contractReference, String contractText) {
        log.info("AI Extraction started for contract: {}", contractReference);

        List<ExtractedObligation> extracted = simulateNlpExtraction(contractReference, contractText);

        List<Obligation> results = extracted.stream().map(e -> {
            // Set audit context: AI-generated, no user
            ChangeContext.set("AI NLP extraction — automated pipeline", null, true);
            try {
                Obligation ob = Obligation.builder()
                        .contractReference(contractReference)
                        .obligationType(e.type())
                        .description(e.description())
                        .deadline(e.deadline())
                        .status(ObligationStatus.PENDING)
                        .metadata(e.metadata())
                        .build();
                return obligationRepository.save(ob);
            } finally {
                ChangeContext.clear();
            }
        }).toList();

        log.info("AI Extraction complete: {} obligations created for {}", results.size(), contractReference);
        return results;
    }

    // -------------------------------------------------------------------------
    // Simulated NLP — replace with real LLM API call in production
    // -------------------------------------------------------------------------

    private List<ExtractedObligation> simulateNlpExtraction(String contractRef, String text) {
        // In a real system: call OpenAI / Gemini / custom NLP pipeline
        // For demo: return deterministic obligations based on contract reference
        return List.of(
                new ExtractedObligation(
                        "Payment",
                        "Vendor payment of invoice #" + contractRef.substring(contractRef.length() - 3)
                                + " as stated in Section 4.2. Payment due within 30 days of invoice receipt.",
                        LocalDate.now().plusDays(30),
                        Map.of("clause", "4.2", "amount_usd", 50000, "party", "Vendor ABC Ltd")),
                new ExtractedObligation(
                        "Delivery",
                        "Final software deliverable must be submitted to client portal per Schedule B.",
                        LocalDate.now().plusDays(60),
                        Map.of("clause", "7.1", "deliverable_type", "software", "party", "Client Corp")),
                new ExtractedObligation(
                        "Compliance",
                        "Both parties must maintain GDPR compliance documentation and respond to DSARs within 72 hours.",
                        LocalDate.now().plusDays(7),
                        Map.of("clause", "12.4", "regulation", "GDPR", "response_window_hours", 72)),
                new ExtractedObligation(
                        "Confidentiality",
                        "All proprietary data shared during the engagement must remain confidential for 5 years post-termination.",
                        LocalDate.now().plusYears(5),
                        Map.of("clause", "9.1", "duration_years", 5, "scope", "all shared materials")));
    }

    record ExtractedObligation(
            String type,
            String description,
            LocalDate deadline,
            Map<String, Object> metadata) {
    }
}
