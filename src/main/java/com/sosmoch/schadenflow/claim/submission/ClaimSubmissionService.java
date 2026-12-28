package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.documents.ClaimDocumentService;
import com.sosmoch.schadenflow.claim.domain.*;
import com.sosmoch.schadenflow.claim.dto.ClaimDtos;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimRequestException;
import com.sosmoch.schadenflow.core.identity.Performers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

@Service
public class ClaimSubmissionService {
    private final ClaimContractGateway contracts;
    private final ClaimNumberGenerator numberGenerator;
    private final ClaimDocumentService documents;
    private final ClaimRepository claims;
    private final ClaimStatusHistoryRepository history;
    private final TransactionTemplate tx;

    public ClaimSubmissionService(ClaimContractGateway contracts, ClaimNumberGenerator numberGenerator, ClaimDocumentService documents, ClaimRepository claims, ClaimStatusHistoryRepository history, TransactionTemplate tx) {
        this.contracts = contracts;
        this.numberGenerator = numberGenerator;
        this.documents = documents;
        this.claims = claims;
        this.history = history;
        this.tx = tx;
    }

    public ClaimDtos.PreparedUploads preparedUploads(List<ClaimDtos.UploadRequest> files){
        UUID claimId = UUID.randomUUID();
        return new ClaimDtos.PreparedUploads(claimId, documents.prepareUploads(claimId, files));
    }

    public ClaimDtos.ClaimReceipt submit(UUID insuredClientId, ClaimDtos.SubmitClaimCommand command){
        contracts.validateForSubmission(command.contractId(), insuredClientId);
        if(claims.existsById(command.claimId())){
            throw new InvalidClaimRequestException("Claim already submitted");
        }
        List<ClaimDtos.DocumentRef> refs = command.documents() == null ? List.of() : command.documents();
        documents.verify(command.claimId(), refs);

        String claimNumber = numberGenerator.next();

        return tx.execute(status -> {
            Claim claim = Claim.submit(command.claimId(), insuredClientId, command.contractId(), claimNumber, command.incidentDate(),
                    command.amount(), command.description());
            claims.save(claim);
            documents.persist(claim, refs);
            history.save(ClaimStatusHistory.of(claim.getId(), null, claim.getStatus(),
                    insuredClientId, Performers.CLIENT, null));
            return new ClaimDtos.ClaimReceipt(claim.getId(), claim.getClaimNumber(), claim.getStatus(), claim.getSubmittedAt());
        });
    }
}
