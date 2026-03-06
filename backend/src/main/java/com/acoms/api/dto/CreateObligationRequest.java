package com.acoms.api.dto;

import lombok.Data;

import java.util.Map;

/**
 * DTO for POST /obligations — creates a new obligation.
 * Used both by the AI extraction pipeline and by manual creation.
 */
@Data
public class CreateObligationRequest {
    private String contractReference;
    private String obligationType;
    private String description;
    private String deadline; // ISO date string e.g. "2026-12-31"
    private Map<String, Object> metadata;
}
