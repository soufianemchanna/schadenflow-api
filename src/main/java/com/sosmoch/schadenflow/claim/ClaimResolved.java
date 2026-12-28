package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimResolved(UUID claimId, String claimNumber, UUID insuredClientId,
                            UUID agentId, LocalDateTime occurredAt) implements ClaimDomainEvent {
}
