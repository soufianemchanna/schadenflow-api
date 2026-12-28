package com.sosmoch.schadenflow.claim.assignment;


import com.sosmoch.schadenflow.agent.AgentFacade;
import com.sosmoch.schadenflow.agent.AssignableAgent;
import com.sosmoch.schadenflow.agent.Specialization;
import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimRequestException;
import com.sosmoch.schadenflow.claim.lifecycle.ClaimCommandService;
import com.sosmoch.schadenflow.claim.integration.ClaimContractGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository.AgentLoadRow;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimAssignmentService {

    private final ClaimRepository claims;
    private final ClaimContractGateway contracts;
    private final ClaimSpecializationMapper mapper;
    private final AgentFacade agents;
    private final ClaimCommandService commands;

    /**
     * @return true if the claim got an agent. false = nothing to do or nobody available (the retry job tries again).
     * Joins the caller's transaction (listener) or opens one (scheduled job), so the agent lock lives until commit.
     */
    @Transactional
    public boolean tryAutoAssign(UUID claimId){
        Claim claim = claims.findById(claimId).orElse(null);
        if(claim == null || claim.getStatus() != ClaimStatus.VALIDATED) return false;

        Set<Specialization> acceptable = contracts.find(claim.getContractId())
                .map(contractView -> mapper.acceptableFor(contractView.productType()))
                .orElseGet(() -> EnumSet.of(Specialization.ALL));

        List<AssignableAgent> candidates = agents.findAssignableAgents(acceptable);
        if(candidates.isEmpty()){
            log.info("No agents available for claim {} (accepting {})", claim.getClaimNumber(), acceptable);
            return false;
        }

        for (AssignableAgent candidate : rank(candidates)) {
            if (agents.lockAssignableAgent(candidate.id()).isPresent()) {     // re-checked under the row lock
                commands.assign(claimId, ClaimActor.system(), candidate.id());
                log.info("Claim {} auto-assigned to agent {}", claim.getClaimNumber(), candidate.agentName());
                return true;
            }
        }

        return false; // every candidate was deactivated or made unavailable in the meantime
    }

    /** Admin: assign a VALIDATED claim that the auto-assigner could not place. */
    @Transactional
    public void assignManually(UUID claimId, ClaimActor admin, UUID agentId) {
        lockOrFail(agentId);
        commands.assign(claimId, admin, agentId);
    }

    /** Admin: move a claim that already has an agent to another one. */
    @Transactional
    public void reassign(UUID claimId, ClaimActor admin, UUID newAgentId) {
        lockOrFail(newAgentId);
        commands.reassign(claimId, admin, newAgentId);
    }

    private List<AssignableAgent> rank(List<AssignableAgent> candidates){
        List<UUID> ids = candidates.stream().map(AssignableAgent::id).toList();
        Map<UUID, AgentLoadRow> load = claims.loadByAgents(ids, ClaimStatus.activeStatus())
                .stream().collect(Collectors.toMap(AgentLoadRow::getAgentId, row -> row));

        return candidates.stream()
                .sorted(Comparator
                        .comparingLong((AssignableAgent a) -> activeCount(load, a.id()))
                        .thenComparing(a -> a.specialization() == Specialization.ALL)
                        .thenComparing(a -> lastAssigned(load, a.id()),
                                Comparator.nullsFirst(Comparator.<LocalDateTime>naturalOrder()))
                )
                .toList();
    }

    private void lockOrFail(UUID agentId) {
        agents.lockAssignableAgent(agentId)
                .orElseThrow(() -> new InvalidClaimRequestException("The agent is not active and available"));
    }

    private static long activeCount(Map<UUID, AgentLoadRow> load, UUID agentId) {
        AgentLoadRow row = load.get(agentId);
        return row == null || row.getActiveCount() == null ? 0 : row.getActiveCount();
    }

    private static LocalDateTime lastAssigned(Map<UUID, AgentLoadRow> load, UUID agentId) {
        AgentLoadRow row = load.get(agentId);
        return row == null ? null : row.getLastAssignedAt();
    }
}
