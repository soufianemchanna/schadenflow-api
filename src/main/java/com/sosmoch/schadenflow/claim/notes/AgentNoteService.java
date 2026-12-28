package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.domain.ClaimAccessPolicy;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import com.sosmoch.schadenflow.claim.dto.ClaimDtos;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimRequestException;
import com.sosmoch.schadenflow.core.identity.Performers;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AgentNoteService {
    private static final int MAX_LENGTH = 2000;

    private final ClaimRepository claims;
    private final AgentNoteRepository notes;

    AgentNoteService(ClaimRepository claims, AgentNoteRepository notes) {
        this.claims = claims;
        this.notes = notes;
    }

    /** Only the agent the claim is assigned to. */
    @Transactional
    public ClaimDtos.AgentNoteView add(UUID claimId, ClaimActor agent, String content) {
        if (agent.role() != Performers.AGENT) {
            throw new AccessDeniedException("Only agents can add notes");
        }
        if (content == null || content.isBlank() || content.length() > MAX_LENGTH) {
            throw new InvalidClaimRequestException("A note must be between 1 and " + MAX_LENGTH + " characters");
        }
        Claim claim = ClaimAccessPolicy.load(claims, claimId, agent);   // assigned agent only
        return toView(notes.save(AgentNote.builder()
                .claim(claim)
                .agentId(agent.id())
                .noteContent(content.strip())
                .build()));
    }

    /** Assigned agent or admin. Clients never see notes. */
    @Transactional(readOnly = true)
    public List<ClaimDtos.AgentNoteView> list(UUID claimId, ClaimActor actor) {
        if (actor.role() != Performers.AGENT && actor.role() != Performers.ADMIN) {
            throw new AccessDeniedException("Notes are internal");
        }
        ClaimAccessPolicy.load(claims, claimId, actor);
        return notes.findByClaimIdOrderByCreatedAtDesc(claimId).stream().map(AgentNoteService::toView).toList();
    }

    private static ClaimDtos.AgentNoteView toView(AgentNote n) {
        return new ClaimDtos.AgentNoteView(n.getId(), n.getAgentId(), n.getNoteContent(), n.getCreatedAt());
    }
}
