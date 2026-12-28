package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimSubmitted(UUID claimId, String claimNumber, UUID clientId, LocalDateTime
                             occurredAt) implements ClaimDomainEvent {
}
