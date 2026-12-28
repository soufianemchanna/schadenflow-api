package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.agent.AgentFacade;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.core.identity.UserPrincipal;
import com.sosmoch.schadenflow.insuredclient.InsuredClientFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ClaimActorResolver {
    private final InsuredClientFacade insuredClients;
    private final AgentFacade agents;

    ClaimActor client(UserPrincipal principal) {
        return ClaimActor.client(insuredClients.findInsuredClientIdByUserId(principal.id())
                .orElseThrow(() -> new AccessDeniedException("No client profile linked to this account")));
    }

    ClaimActor agent(UserPrincipal principal) {
        return ClaimActor.agent(agents.findAgentIdByUserId(principal.id())
                .orElseThrow(() -> new AccessDeniedException("No agent profile linked to this account")));
    }

    ClaimActor admin(UserPrincipal principal) {
        return ClaimActor.admin(principal.id());
    }
}
