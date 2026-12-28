package com.sosmoch.schadenflow.claim.assignment;


import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
class UnassignedClaimsRetry {
    private static final int BATCH_SIZE = 50;

    private final ClaimRepository claims;
    private final ClaimAssignmentService assignment;

    UnassignedClaimsRetry(ClaimRepository claims, ClaimAssignmentService assignment) {
        this.claims = claims;
        this.assignment = assignment;
    }

    // Oldest validated claims come first
    @Scheduled(initialDelayString = "PT2M", fixedDelayString = "PT5M")
    void retry(){
        for(UUID claimId : claims.findIdsByStatus(ClaimStatus.VALIDATED, PageRequest.of(0, BATCH_SIZE))){
            try {
                assignment.tryAutoAssign(claimId);
            } catch (RuntimeException e){
                log.warn("Failed to auto-assign claim {}", claimId, e);
            }
        }
    }
}
