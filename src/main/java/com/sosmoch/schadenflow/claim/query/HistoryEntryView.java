package com.sosmoch.schadenflow.claim.query;

import com.sosmoch.schadenflow.claim.ClaimStatus;

import java.time.LocalDateTime;

public record HistoryEntryView(ClaimStatus fromStatus, ClaimStatus toStatus,
                               com.sosmoch.schadenflow.core.identity.Performers actorRole, String note, LocalDateTime at) {}