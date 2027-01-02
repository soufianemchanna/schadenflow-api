package com.sosmoch.schadenflow.claim.lifecycle;


import com.sosmoch.schadenflow.claim.documents.ClaimDocumentService;
import com.sosmoch.schadenflow.claim.documents.DocumentRef;
import com.sosmoch.schadenflow.claim.documents.UploadRequest;
import com.sosmoch.schadenflow.claim.documents.UploadTarget;
import com.sosmoch.schadenflow.claim.domain.*;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimTransitionException;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimRequestException;
import com.sosmoch.schadenflow.core.identity.Performers;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static com.sosmoch.schadenflow.core.identity.Performers.*;

@Service
public class ClaimCommandService {
    private final ClaimTransitionExecutor executor;
    private final ClaimRepository claims;
    private final ClaimDocumentService documents;

    ClaimCommandService(ClaimTransitionExecutor executor, ClaimRepository claims, ClaimDocumentService documents) {
        this.executor = executor;
        this.claims = claims;
        this.documents = documents;
    }

    // ---------------------------------------------------------------- automation (step 3)

    public void startReview(UUID claimId) {
        executor.apply(claimId, ClaimActor.system(), null, Claim::startReview);
    }

    public void validate(UUID claimId) {
        executor.apply(claimId, ClaimActor.system(), null, Claim::validate);
    }

    public void reject(UUID claimId, String reason) {
        executor.apply(claimId, ClaimActor.system(), reason, c -> c.reject(reason));
    }

    // ---------------------------------------------------------------- admin / system

    /** Step 4 wraps this with the "agent is active and assignable" check. */
    public void assign(UUID claimId, ClaimActor actor, UUID agentId) {
        requireRole(actor, ADMIN, SYSTEM);
        executor.apply(claimId, actor, null, c -> c.assign(agentId));
    }

    public void reassign(UUID claimId, ClaimActor admin, UUID newAgentId) {
        requireRole(admin, ADMIN);
        executor.apply(claimId, admin, "Reassigned to agent " + newAgentId, c -> c.reassign(newAgentId));
    }

    public void close(UUID claimId, ClaimActor actor) {
        requireRole(actor, CLIENT, SYSTEM);
        executor.apply(claimId, actor, null, c -> c.close(actor.role() == SYSTEM));
    }

    /** Used by the auto-close job */
    public void autoClose(UUID claimId, String note) {
        executor.apply(claimId, ClaimActor.system(), note, c -> c.close(true));
    }

    // ---------------------------------------------------------------- agent

    public void start(UUID claimId, ClaimActor agent) {
        requireRole(agent, AGENT);
        executor.apply(claimId, agent, null, Claim::start);
    }

    /** AGENT (in progress) or SYSTEM (rule chain, during review). */
    public void requestInfo(UUID claimId, ClaimActor actor, String message) {
        requireRole(actor, AGENT, SYSTEM);
        executor.apply(claimId, actor, message, c -> c.requestMoreInfo(message));
    }

    public void resolve(UUID claimId, ClaimActor agent, String resolutionNote) {
        requireRole(agent, AGENT);
        executor.apply(claimId, agent, resolutionNote, c -> c.resolve(resolutionNote));
    }

    // ---------------------------------------------------------------- client: answer an info request

    public List<UploadTarget> prepareInfoUploads(UUID claimId, ClaimActor client, List<UploadRequest> files) {
        requireRole(client, CLIENT);
        requireNeedMoreInfo(ClaimAccessPolicy.load(claims, claimId, client));
        return documents.prepareUploads(claimId, files);
    }

    public void provideInfo(UUID claimId, ClaimActor client, String message, List<DocumentRef> refs) {
        requireRole(client, CLIENT);
        requireNeedMoreInfo(ClaimAccessPolicy.load(claims, claimId, client));

        List<DocumentRef> docs = refs == null ? List.of() : refs;
        if (docs.isEmpty() && (message == null || message.isBlank())) {
            throw new InvalidClaimRequestException("Provide a message or at least one document");
        }
        documents.verify(claimId, docs);                       // S3 calls, outside any transaction

        executor.apply(claimId, client, message, claim -> {    // runs inside the executor's transaction
            documents.persist(claim, docs);
            claim.provideInfo();
        });
    }

    // ---------------------------------------------------------------- helpers

    private static void requireNeedMoreInfo(Claim claim) {
        if (claim.getStatus() != ClaimStatus.NEED_MORE_INFO) {
            throw InvalidClaimTransitionException.forAction(claim.getId(), claim.getStatus(), "provideInfo");
        }
    }

    private static void requireRole(ClaimActor actor, Performers... allowed) {
        if (!List.of(allowed).contains(actor.role())) {
            throw new AccessDeniedException("Role " + actor.role() + " cannot perform this action");
        }
    }
}
