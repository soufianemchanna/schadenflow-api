package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimClosed (
        UUID claimId, String claimNumber, UUID insuredClientId,
        boolean automatic, LocalDateTime occurredAt
) implements ClaimDomainEvent {
}
