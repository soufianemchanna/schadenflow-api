package com.sosmoch.schadenflow.claim.exceptions;

import com.sosmoch.schadenflow.claim.ClaimStatus;
import lombok.Getter;

import java.util.UUID;

@Getter
public class InvalidClaimTransitionException extends RuntimeException {
    private final UUID claimId;
    private final ClaimStatus currentStatus;

    public InvalidClaimTransitionException(UUID claimId, ClaimStatus currentStatus, String message) {
        super(message);
        this.claimId = claimId;
        this.currentStatus = currentStatus;
    }

    public static InvalidClaimTransitionException of(UUID claimId, ClaimStatus from, ClaimStatus to) {
        return new InvalidClaimTransitionException(claimId, from,
                "Claim %s cannot move from %s to %s".formatted(claimId, from, to));
    }

    public static InvalidClaimTransitionException forAction(UUID claimId, ClaimStatus current, String action) {
        return new InvalidClaimTransitionException(claimId, current, "Claim %s cannot perform '%s' while %s".formatted(claimId, action, current));
    }
}
