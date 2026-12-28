package com.sosmoch.schadenflow.claim.web;


import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.assignment.ClaimAssignmentService;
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
@RequestMapping("/api/admin/claims")
@Tag(name = "Admin / Claim", description = "Supervise claims and assignments")
@RequiredArgsConstructor
public class ClaimByAdminController {
    private final ClaimAssignmentService assignment;
    private final ClaimQueryService queries;
    private final ClaimActorResolver actors;

    @GetMapping
    public Page<ClaimView> search(@RequestParam(required = false) UUID clientId,
                                  @RequestParam(required = false) UUID agentId,
                                  @RequestParam(required = false) ClaimStatus status,
                                  @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return queries.search(clientId, agentId, status, pageable);
    }

    @GetMapping("/{id}")
    public ClaimDetailView detail(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.detail(id, actors.admin(principal));
    }

    @GetMapping("/{id}/history")
    public List<HistoryEntryView> history(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.history(id, actors.admin(principal));
    }

    /** For VALIDATED claims the auto-assigner could not place. */
    @PostMapping("/{id}/assign")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assign(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id,
                       @Valid @RequestBody AgentIdRequest request) {
        assignment.assignManually(id, actors.admin(principal), request.agentId());
    }

    /** For claims that already have an agent (this is how an admin frees an agent before deactivating). */
    @PostMapping("/{id}/reassign")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reassign(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id,
                         @Valid @RequestBody AgentIdRequest request) {
        assignment.reassign(id, actors.admin(principal), request.agentId());
    }
}
