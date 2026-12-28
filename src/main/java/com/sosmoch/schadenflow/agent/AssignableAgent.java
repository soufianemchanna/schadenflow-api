package com.sosmoch.schadenflow.agent;

import java.util.UUID;

public record AssignableAgent(UUID id, UUID userId, String agentName, Specialization specialization) {
}
