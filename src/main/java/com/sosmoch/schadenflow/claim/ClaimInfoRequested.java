package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimInfoRequested(UUID claimId, String claimNumber, UUID insuredClientId,
                                 UUID assignedAgentId, String message, LocalDateTime occurredAt) implements ClaimDomainEvent {
}
