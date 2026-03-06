package com.acoms.api.dto;

import com.acoms.domain.AuditActionType;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/** Read-only DTO returned for every audit record. */
@Data
@Builder
public class AuditRecordResponse {
    private UUID id;
    private UUID obligationId;
    private UUID userId;
    private OffsetDateTime changeTimestamp;
    private Map<String, Object> previousValue;
    private Map<String, Object> newValue;
    private String changeReason;
    private AuditActionType actionType;
    private boolean isAiGenerated;
}
