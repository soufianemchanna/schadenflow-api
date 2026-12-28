package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.domain.*;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.dto.ClaimDtos;
import com.sosmoch.schadenflow.infrastructure.storage.StorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ClaimQueryService {
    private static final Duration DOWNLOAD_URL_TTL = Duration.ofMinutes(10);

    private final ClaimRepository claims;
    private final ClaimDocumentRepository documents;
    private final ClaimStatusHistoryRepository history;
    private final StorageService storage;

    ClaimQueryService(ClaimRepository claims, ClaimDocumentRepository documents,
                      ClaimStatusHistoryRepository history, StorageService storage) {
        this.claims = claims;
        this.documents = documents;
        this.history = history;
        this.storage = storage;
    }

    /** clientId / agentId come from the authenticated principal. */
    public Page<ClaimDtos.ClaimView> forClient(UUID insuredClientId, ClaimStatus status, Pageable pageable) {
        return claims.findAll(ClaimSpecifications.filter(insuredClientId, null, status), pageable)
                .map(ClaimQueryService::toView);
    }

    public Page<ClaimDtos.ClaimView> forAgent(UUID agentId, ClaimStatus status, Pageable pageable) {
        return claims.findAll(ClaimSpecifications.filter(null, agentId, status), pageable)
                .map(ClaimQueryService::toView);
    }

    /** Admin: every filter optional. */
    public Page<ClaimDtos.ClaimView> search(UUID clientId, UUID agentId, ClaimStatus status, Pageable pageable) {
        return claims.findAll(ClaimSpecifications.filter(clientId, agentId, status), pageable)
                .map(ClaimQueryService::toView);
    }

    public ClaimDtos.ClaimDetailView detail(UUID claimId, ClaimActor actor) {
        Claim claim = ClaimAccessPolicy.load(claims, claimId, actor);
        List<ClaimDtos.ClaimDocumentView> docs = documents.findByClaimIdOrderByUploadedAtAsc(claimId).stream()
                .map(d -> new ClaimDtos.ClaimDocumentView(d.getId(), d.getFileName(), d.getMimeType(), d.getFileSizeBytes(),
                        d.getUploadedAt(), storage.generateDownloadUrl(d.getObjectKey()).toString()))
                .toList();
        return new ClaimDtos.ClaimDetailView(toView(claim), docs);
    }

    /** Doubles as the client's status timeline. No actor ids are exposed. */
    public List<ClaimDtos.HistoryEntryView> history(UUID claimId, ClaimActor actor) {
        ClaimAccessPolicy.load(claims, claimId, actor);
        return history.findByClaimIdOrderByCreatedAtAsc(claimId).stream()
                .map(h -> new ClaimDtos.HistoryEntryView(h.getFromStatus(), h.getToStatus(),
                        h.getActorRole(), h.getNote(), h.getCreatedAt()))
                .toList();
    }

    private static ClaimDtos.ClaimView toView(Claim c) {
        return new ClaimDtos.ClaimView(c.getId(), c.getClaimNumber(), c.getContractId(), c.getIncidentDate(),
                c.getAmount(), c.getDescription(), c.getStatus(), c.getAssignedAgentId(),
                c.getRejectionReason(), c.getResolutionReason(),
                c.getSubmittedAt(), c.getUpdatedAt(), c.getResolvedAt());
    }
}
