package com.sosmoch.schadenflow.claim.lifecycle;


import com.sosmoch.schadenflow.claim.domain.*;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.function.Consumer;

@Service
public class ClaimTransitionExecutor {

    private final ClaimRepository claims;
    private final ClaimStatusHistoryRepository history;

    public ClaimTransitionExecutor(ClaimRepository claimRepository, ClaimStatusHistoryRepository claimStatusHistoryRepository) {
        this.claims = claimRepository;
        this.history = claimStatusHistoryRepository;
    }

    @Transactional
    public Claim apply(UUID claimId, ClaimActor actor, String note,Consumer<Claim> action){
        Claim claim = ClaimAccessPolicy.load(claims, claimId, actor);
        ClaimStatus from = claim.getStatus();

        action.accept(claim);
        claims.save(claim);
        history.save(ClaimStatusHistory.of(claimId, from, claim.getStatus(), actor.id(), actor.role(), note));
        return claim;
    }
}
