package com.sosmoch.schadenflow.claim.assignment;


import com.sosmoch.schadenflow.claim.ClaimValidated;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class ClaimAutoAssigner {
    private  final ClaimAssignmentService assignmentService;

    ClaimAutoAssigner(ClaimAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @ApplicationModuleListener
    void on(ClaimValidated event){
        assignmentService.tryAutoAssign(event.claimId());
    }
}
