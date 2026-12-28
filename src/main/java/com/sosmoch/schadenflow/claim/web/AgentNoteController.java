package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.notes.AgentNoteService;
import com.sosmoch.schadenflow.core.identity.UserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.sosmoch.schadenflow.claim.dto.ClaimDtos.*;
import com.sosmoch.schadenflow.claim.internal.ClaimRequests.*;

import java.util.List;
import java.util.UUID;


/** Internal notes: written by the assigned agent, readable by that agent and by admins. Never by clients. */
@RestController
@RequestMapping("/api")
@Tag(name = "Agent / Claim notes", description = "Internal notes on a claim")
@RequiredArgsConstructor
public class AgentNoteController {
    private final AgentNoteService notes;
    private final ClaimActorResolver actors;

    @PostMapping("/agent/claims/{claimId}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public AgentNoteView add(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID claimId,
                             @Valid @RequestBody NoteRequest request) {
        return notes.add(claimId, actors.agent(principal), request.content());
    }

    @GetMapping("/agent/claims/{claimId}/notes")
    public List<AgentNoteView> listAsAgent(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID claimId) {
        return notes.list(claimId, actors.agent(principal));
    }

    @GetMapping("/admin/claims/{claimId}/notes")
    public List<AgentNoteView> listAsAdmin(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID claimId) {
        return notes.list(claimId, actors.admin(principal));
    }
}
