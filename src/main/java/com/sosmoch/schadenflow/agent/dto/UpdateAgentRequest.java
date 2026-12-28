package com.sosmoch.schadenflow.agent.dto;

import com.sosmoch.schadenflow.agent.Specialization;

public record UpdateAgentRequest(
        String agentName,
        Specialization specialization
) {
}
