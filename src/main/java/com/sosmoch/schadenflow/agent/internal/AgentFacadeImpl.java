package com.sosmoch.schadenflow.agent.internal;


import com.sosmoch.schadenflow.agent.AgentFacade;
import com.sosmoch.schadenflow.agent.AssignableAgent;
import com.sosmoch.schadenflow.agent.Specialization;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class AgentFacadeImpl implements AgentFacade {

    private final AgentRepository agentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AssignableAgent> findAssignableAgents(Collection<Specialization> specializations) {
        if(specializations.isEmpty()) return List.of();
        return agentRepository.findByActiveTrueAndAvailableTrueAndSpecializationIn(specializations)
                .stream().map(AgentFacadeImpl::toAssignable).toList();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<AssignableAgent> lockAssignableAgent(UUID agentId) {
        return agentRepository.findByIdForUpdate(agentId)
                .filter(a -> a.isActive() && a.isAvailable())
                .map(AgentFacadeImpl::toAssignable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> findAgentIdByUserId(UUID userId) {
        return agentRepository.findByUserId(userId).map(Agent::getId);
    }

    private static AssignableAgent toAssignable(Agent agent){
        return new AssignableAgent(agent.getId(), agent.getUserId(), agent.getAgentName(), agent.getSpecialization());
    }
}
