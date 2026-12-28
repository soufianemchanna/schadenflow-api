package com.sosmoch.schadenflow.claim.internal;

import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.claim.exceptions.ClaimNotFoundException;

import java.util.UUID;

final class ClaimAccessPolicy {

    private ClaimAccessPolicy() {}

    static boolean canAccess(Claim claim, ClaimActor actor){
        return switch (actor.role()){
            case ADMIN, SYSTEM -> true;
            case CLIENT -> claim.getInsuredClientId().equals(actor.id());
            case AGENT -> actor.id() != null && actor.id().equals(claim.getAssignedAgentId());
            case EXTERNAL -> false;
        };
    }

    static Claim load(ClaimRepository repository, UUID claimId, ClaimActor actor){
        return repository.findById(claimId)
                .filter(claim -> canAccess(claim, actor))
                .orElseThrow(() -> new ClaimNotFoundException(claimId));
    }
}
