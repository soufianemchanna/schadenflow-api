package com.sosmoch.schadenflow.claim;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimReassigned(UUID claimId, String claimNumber, UUID insuredClientId,
                              UUID previousAgentId, UUID newAgentId, LocalDateTime occurredAt) implements ClaimDomainEvent {}
