package com.acoms.api.dto;

import com.acoms.domain.ObligationStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for PATCH /obligations/{id}
 * change_reason is mandatory for all manual updates.
 */
@Data
public class UpdateObligationRequest {

    private ObligationStatus status;
    private LocalDate deadline;
    private String description;
    private Map<String, Object> metadata;

    /** Mandatory — enforced by @NotBlank and caught as 400 Bad Request */
    @NotBlank(message = "change_reason is mandatory for every obligation update")
    private String changeReason;

    /** The authenticated user performing the override */
    private UUID userId;
}
