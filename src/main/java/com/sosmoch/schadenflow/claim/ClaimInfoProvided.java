package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimInfoProvided (UUID claimId, String claimNumber, UUID insuredClientId,
                                 UUID assignedAgentId, ClaimStatus resumedStatus,
                                 LocalDateTime occurredAt) implements ClaimDomainEvent {
}
