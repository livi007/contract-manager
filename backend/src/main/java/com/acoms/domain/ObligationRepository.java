package com.acoms.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ObligationRepository extends JpaRepository<Obligation, UUID> {

    List<Obligation> findByStatus(ObligationStatus status);

    @Query("SELECT o FROM Obligation o WHERE o.deadline IS NOT NULL AND o.deadline < CURRENT_DATE AND o.status != 'ARCHIVED'")
    List<Obligation> findOverdueObligations();
}
