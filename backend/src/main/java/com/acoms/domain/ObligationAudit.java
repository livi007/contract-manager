package com.acoms.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Immutable audit record — only INSERT operations are allowed on this table.
 * Every change to an Obligation creates one row here.
 */
@Entity
@Table(name = "obligation_audit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObligationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "obligation_id", nullable = false)
    private UUID obligationId;

    /** The user who triggered the change. NULL for AI-generated changes. */
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "change_timestamp", nullable = false)
    private OffsetDateTime changeTimestamp;

    /** Previous state snapshot stored as structured JSON for field-level diffing. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "previous_value", columnDefinition = "jsonb")
    private Map<String, Object> previousValue;

    /** New state snapshot after the change. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "new_value", columnDefinition = "jsonb")
    private Map<String, Object> newValue;

    @Column(name = "change_reason", nullable = false)
    private String changeReason;

    @Column(name = "action_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private AuditActionType actionType;

    /** Distinguishes AI-extraction events from human manual overrides. */
    @Column(name = "is_ai_generated", nullable = false)
    private boolean isAiGenerated;

    @PrePersist
    protected void onCreate() {
        changeTimestamp = OffsetDateTime.now();
    }
}
