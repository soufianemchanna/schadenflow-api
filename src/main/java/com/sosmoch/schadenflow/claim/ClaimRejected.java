package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimRejected(UUID claimId, String claimNumber, UUID insuredClientId,
                            String reason, LocalDateTime occurredAt) implements ClaimDomainEvent {
}
