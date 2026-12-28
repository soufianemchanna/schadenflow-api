package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimAssigned(UUID claimId, String claimNumber, UUID insuredClientId,
                            UUID agentId, LocalDateTime occurredAt) implements ClaimDomainEvent {
}
