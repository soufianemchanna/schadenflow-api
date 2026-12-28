package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimValidated(UUID claimId, String claimNumber, UUID insuredClientId,
                             LocalDateTime occurredAt) implements ClaimDomainEvent {
}
