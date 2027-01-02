package com.sosmoch.schadenflow.claim.domain;

import com.sosmoch.schadenflow.claim.ClaimStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ClaimRepository extends JpaRepository<Claim, UUID>, JpaSpecificationExecutor<Claim> {
    List<Claim> findByInsuredClientId(UUID insuredClientId);
    List<Claim> findByAssignedAgentId(UUID assignedAgentId);
    List<Claim> findByStatus(ClaimStatus status);
    List<Claim> findByInsuredClientIdAndStatus(UUID insuredClientId, ClaimStatus status);

    long countByAssignedAgentIdAndStatusIn(UUID assignedAgentId, Collection<ClaimStatus> statuses);

    @Query("SELECT c.id FROM Claim c WHERE c.status = :status ORDER BY c.submittedAt ASC")
    List<UUID> findIdsByStatus(@Param("status") ClaimStatus status, Pageable pageable);


    @Query("""
        SELECT c.assignedAgentId as agentId, COUNT(c) as total
        FROM Claim c
        WHERE c.assignedAgentId IN :assignedAgentIds AND c.status IN :statuses
        GROUP BY c.assignedAgentId
    """
    )
    List<AgentClaimCount> countByAssignedAgentIdInAndStatusIn(@Param("assignedAgentIds") Collection<UUID> assignedAgentIds, @Param("statuses") Collection<ClaimStatus> statuses);

    @Query("""
        select c.assignedAgentId as agentId,
             sum(case when c.status in :active then 1 else 0 end) as activeCount,
             max(c.assignedAt) as lastAssignedAt
                 from Claim c where c.assignedAgentId in :agentIds
                     group by c.assignedAgentId
    """)
    List<AgentLoadRow> loadByAgents(@Param("agentIds") Collection<UUID> agentIds,@Param("active") Collection<ClaimStatus> active);

    @Query("""
    SELECT c.claimNumber from Claim c
        WHERE c.contractId = :contractId
            and c.incidentDate = :incidentDate
                and c.amount = :amount
                    and c.id <> :id
                        and c.status <> :excluded
    """)
    List<String> findDuplicateClaimNumbers(@Param("contractId") UUID contractId,@Param("incidentDate") LocalDate incidentDate,@Param("amount") BigDecimal amount,@Param("id") UUID id,@Param("excluded") ClaimStatus excluded);

    interface AgentClaimCount{
        UUID getAgentId();
        Long getTotal();
    }

    interface AgentLoadRow{
        UUID getAgentId();
        Long getActiveCount();
        LocalDateTime getLastAssignedAt();
    }

    @Query("""
        SELECT c.id FROM Claim c
        WHERE c.status = :status AND c.resolvedAt < :cutoff
        ORDER BY c.resolvedAt ASC
        """)
    List<UUID> findIdsResolvedBefore(@Param("status") ClaimStatus status,
                                     @Param("cutoff") LocalDateTime cutoff,
                                     Pageable pageable);
}
