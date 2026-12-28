package com.sosmoch.schadenflow.claim.exceptions;

import java.util.UUID;

public class ClaimNotFoundException extends RuntimeException {
    public ClaimNotFoundException(UUID claimId) {
        super("Claim with ID %s not found".formatted(claimId));
    }
}
