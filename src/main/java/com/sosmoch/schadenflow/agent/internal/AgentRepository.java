package com.sosmoch.schadenflow.agent.internal;

import com.sosmoch.schadenflow.agent.Specialization;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface AgentRepository extends JpaRepository<Agent, UUID>, JpaSpecificationExecutor<Agent> {

    Optional<Agent> findByUserId(UUID userId);
    Optional<Agent> findByEmail(String email);

    Page<Agent> findByAvailableAndSpecialization(Boolean available, Specialization specialization, Pageable pageable);

    List<Agent> findByActiveTrueAndAvailableTrueAndSpecializationIn(Collection<Specialization> specializations);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Agent a WHERE a.id = :id")
    Optional<Agent> findByIdForUpdate(@Param("id") UUID id);

}
