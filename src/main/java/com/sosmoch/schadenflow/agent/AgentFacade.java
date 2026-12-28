package com.sosmoch.schadenflow.agent;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgentFacade {
    List<AssignableAgent> findAssignableAgents(Collection<Specialization> specializations);

    Optional<AssignableAgent> lockAssignableAgent(UUID agentId);

    Optional<UUID> findAgentIdByUserId(UUID userId);
}
