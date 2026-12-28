package com.sosmoch.schadenflow.claim.submission;

import com.sosmoch.schadenflow.claim.documents.DocumentRef;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SubmitClaimCommand(UUID claimId, UUID contractId, LocalDate incidentDate,
                                 BigDecimal amount, String description, List<DocumentRef> documents) {}