package com.sosmoch.schadenflow.claim.web;


import com.sosmoch.schadenflow.claim.documents.PreparedUploads;
import com.sosmoch.schadenflow.claim.documents.UploadTarget;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.lifecycle.ClaimCommandService;
import com.sosmoch.schadenflow.claim.query.ClaimDetailView;
import com.sosmoch.schadenflow.claim.query.ClaimQueryService;
import com.sosmoch.schadenflow.claim.query.ClaimView;
import com.sosmoch.schadenflow.claim.query.HistoryEntryView;
import com.sosmoch.schadenflow.claim.submission.ClaimReceipt;
import com.sosmoch.schadenflow.claim.submission.ClaimSubmissionService;
import com.sosmoch.schadenflow.core.identity.UserPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.sosmoch.schadenflow.claim.web.ClaimRequests.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/client/claims")
@Tag(name = "Client / Claim", description = "Submit and follow your claims")
@RequiredArgsConstructor
public class ClaimByClientController {
    private final ClaimSubmissionService submission;
    private final ClaimCommandService commands;
    private final ClaimQueryService queries;
    private final ClaimActorResolver actors;

    // ---- submit (flow: uploads -> PUT files to S3 -> submit)

    @PostMapping("/uploads")
    public PreparedUploads prepareUploads(@Valid @RequestBody PrepareUploadsRequest request) {
        return submission.preparedUploads(request.files());
    }

    @PostMapping
    public ResponseEntity<ClaimReceipt> submit(@AuthenticationPrincipal UserPrincipal principal,
                                               @Valid @RequestBody SubmitClaimRequest request) {
        ClaimActor client = actors.client(principal);
        ClaimReceipt receipt = submission.submit(client.id(), request.toCommand());
        return ResponseEntity.created(URI.create("/api/client/claims/" + receipt.claimId())).body(receipt);
    }

    // ---- read

    @GetMapping
    public Page<ClaimView> myClaims(@AuthenticationPrincipal UserPrincipal principal,
                                    @RequestParam(required = false) ClaimStatus status,
                                    @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return queries.forClient(actors.client(principal).id(), status, pageable);
    }

    @GetMapping("/{id}")
    public ClaimDetailView detail(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.detail(id, actors.client(principal));
    }

    @GetMapping("/{id}/history")
    public List<HistoryEntryView> history(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return queries.history(id, actors.client(principal));
    }

    // ---- answer an information request (flow: info-uploads -> PUT files -> provide-info)

    @PostMapping("/{id}/info-uploads")
    public List<UploadTarget> prepareInfoUploads(@AuthenticationPrincipal UserPrincipal principal,
                                                 @PathVariable UUID id,
                                                 @Valid @RequestBody PrepareUploadsRequest request) {
        return commands.prepareInfoUploads(id, actors.client(principal), request.files());
    }

    @PostMapping("/{id}/provide-info")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void provideInfo(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id,
                            @Valid @RequestBody ProvideInfoRequest request) {
        commands.provideInfo(id, actors.client(principal), request.message(), request.documents());
    }

    @PostMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        commands.close(id, actors.client(principal));
    }
}
