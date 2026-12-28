package com.sosmoch.schadenflow.claim.query;

import com.sosmoch.schadenflow.claim.ClaimStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimView(UUID id, String claimNumber, UUID contractId, LocalDate incidentDate,
                        BigDecimal amount, String description, ClaimStatus status,
                        UUID assignedAgentId, String rejectionReason, String resolutionNote,
                        LocalDateTime submittedAt, LocalDateTime updatedAt, LocalDateTime resolvedAt) {}