package com.sosmoch.schadenflow.claim.web;


import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.lifecycle.ClaimCommandService;
import com.sosmoch.schadenflow.claim.query.ClaimDetailView;
import com.sosmoch.schadenflow.claim.query.ClaimQueryService;
import com.sosmoch.schadenflow.claim.query.ClaimView;
import com.sosmoch.schadenflow.claim.query.HistoryEntryView;
import com.sosmoch.schadenflow.core.identity.UserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.sosmoch.schadenflow.claim.web.ClaimRequests.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/agent/claims")
@Tag(name = "Agent / Claim", description = "Work on claims assigned to you")
@RequiredArgsConstructor
public class ClaimByAgentController {
    private final ClaimCommandService commands;
    private final ClaimQueryService queries;
    private final ClaimActorResolver actors;

    @GetMapping
    public Page<ClaimView> assigned(@AuthenticationPrincipal UserPrincipal principal,
                                    @RequestParam(required = false) ClaimStatus status,
                                    @PageableDefault(size = 20, sort = "assignedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return queries.forAgent(actors.agent(principal).id(), status, pageable);
    }

    @GetMapping("/{id}")
    public ClaimDetailView detail(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.detail(id, actors.agent(principal));
    }

    @GetMapping("/{id}/history")
    public List<HistoryEntryView> history(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.history(id, actors.agent(principal));
    }

    @PostMapping("/{id}/start")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void start(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        commands.start(id, actors.agent(principal));
    }

    @PostMapping("/{id}/request-info")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void requestInfo(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id,
                            @Valid @RequestBody RequestInfoRequest request) {
        commands.requestInfo(id, actors.agent(principal), request.message());
    }

    @PostMapping("/{id}/resolve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resolve(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id,
                        @Valid @RequestBody ResolveRequest request) {
        commands.resolve(id, actors.agent(principal), request.resolutionNote());
    }
}
