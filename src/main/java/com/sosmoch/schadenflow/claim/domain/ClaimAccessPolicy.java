package com.sosmoch.schadenflow.claim.domain;

import com.sosmoch.schadenflow.claim.exceptions.ClaimNotFoundException;

import java.util.UUID;

public final class ClaimAccessPolicy {

    private ClaimAccessPolicy() {}

    public static boolean canAccess(Claim claim, ClaimActor actor){
        return switch (actor.role()){
            case ADMIN, SYSTEM -> true;
            case CLIENT -> claim.getInsuredClientId().equals(actor.id());
            case AGENT -> actor.id() != null && actor.id().equals(claim.getAssignedAgentId());
            case EXTERNAL -> false;
        };
    }

    public static Claim load(ClaimRepository repository, UUID claimId, ClaimActor actor){
        return repository.findById(claimId)
                .filter(claim -> canAccess(claim, actor))
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
    }
}
