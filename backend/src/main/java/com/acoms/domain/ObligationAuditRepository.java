package com.acoms.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ObligationAuditRepository extends JpaRepository<ObligationAudit, UUID> {

    /** Returns paginated audit history for a specific obligation, latest-first. */
    Page<ObligationAudit> findByObligationIdOrderByChangeTimestampDesc(UUID obligationId, Pageable pageable);

    /** Returns recent global audit log across all obligations. */
    Page<ObligationAudit> findAllByOrderByChangeTimestampDesc(Pageable pageable);
}
