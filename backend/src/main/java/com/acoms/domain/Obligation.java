package com.acoms.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Core entity representing a contract obligation.
 * Uses optimistic locking via @Version to detect concurrent modification (→ 409 Conflict).
 */
@Entity
@Table(name = "obligations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(ObligationAuditListener.class)    // Triggers audit capture on every change
public class Obligation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "contract_reference", nullable = false)
    private String contractReference;

    @Column(name = "obligation_type")
    private String obligationType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ObligationStatus status = ObligationStatus.PENDING;

    private LocalDate deadline;

    /**
     * Optimistic locking — prevents concurrent overwrites.
     * Mismatch returns HTTP 409 Conflict.
     */
    @Version
    private Integer version;

    /**
     * JSONB bag for AI-extracted extensible fields (e.g. party names, clause refs).
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
