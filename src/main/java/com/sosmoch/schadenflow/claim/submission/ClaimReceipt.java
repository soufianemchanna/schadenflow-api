package com.sosmoch.schadenflow.claim.submission;

import com.sosmoch.schadenflow.claim.ClaimStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimReceipt(UUID claimId, String claimNumber, ClaimStatus status, LocalDateTime submittedAt) {}
