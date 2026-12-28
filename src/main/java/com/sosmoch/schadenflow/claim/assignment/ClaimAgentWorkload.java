package com.sosmoch.schadenflow.claim.assignment;


import com.sosmoch.schadenflow.agent.AgentWorkloadPort;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
class ClaimAgentWorkload implements AgentWorkloadPort {

    private final ClaimRepository claims;

    public ClaimAgentWorkload(ClaimRepository claimRepository) {
        this.claims = claimRepository;
    }

    @Override
    public long countActiveClaims(UUID agentId) {
        return claims.countByAssignedAgentIdAndStatusIn(agentId, ClaimStatus.activeStatus());
    }

    @Override
    public Map<UUID, Long> countActiveClaims(Collection<UUID> agentIds) {
        Map<UUID, Long> result = new HashMap<>();
        agentIds.forEach(
                id -> result.put(id, 0L)
        );
        if(agentIds.isEmpty()){
            return result;
        }
        claims.loadByAgents(agentIds, ClaimStatus.activeStatus())
                .forEach(row -> result.put(row.getAgentId(), row.getActiveCount()));
        return result;
    }
}
