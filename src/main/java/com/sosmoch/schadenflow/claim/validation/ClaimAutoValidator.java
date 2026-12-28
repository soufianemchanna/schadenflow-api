package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.domain.ClaimActor;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimDocumentRepository;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import com.sosmoch.schadenflow.insuredclient.dto.ContractView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Slf4j
@RequiredArgsConstructor
@Component
class ClaimAutoValidator {
    private static final int MAX_NOTE_LENGTH = 2000;

    private final ClaimRepository claims;
    private final ClaimDocumentRepository documents;
    private final ClaimContractGateway contracts;
    private final ClaimCommandService commands;
    private final List<ClaimValidationRule> rules;

    private void validate(UUID claimId){
        Claim claim = claims.findById(claimId).orElse(null);
        if(claim == null) return;

        // Idempotency
        if(claim.getStatus() == ClaimStatus.SUBMITTED){
            commands.startReview(claimId);
        } else if (claim.getStatus() != ClaimStatus.UNDER_REVIEW) {
            log.debug("Claim {} is {} skipping auto-validation", claim.getClaimNumber(), claim.getStatus());
            return;
        }

        Optional<ContractView> contract = contracts.find(claim.getContractId());
        if (contract.isEmpty()) {
            commands.reject(claimId, "The contract is no longer available");
            return;
        }

        ClaimValidationContext ctx = new ClaimValidationContext(
                claim,
                contract.get(),
                documents.countByClaimId(claimId)
        );

        List<String> rejections = new ArrayList<>();
        List<String> infoRequests = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        for (ClaimValidationRule rule : rules){
            ValidationResult result = rule.evaluate(ctx);
            if(result instanceof ValidationResult.Reject r){
                rejections.add(r.reason());
                codes.add(r.code());
            } else if(result instanceof ValidationResult.NeedInfo n){
                infoRequests.add(n.message());
                codes.add(n.code());
            }
        }

        if (!rejections.isEmpty()) {
            commands.reject(claimId, join(rejections));
            log.info("Claim {} rejected {}", claim.getClaimNumber(), codes);
        } else if (!infoRequests.isEmpty()) {
            commands.requestInfo(claimId, ClaimActor.system(), join(infoRequests));
            log.info("Claim {} needs more info {}", claim.getClaimNumber(), codes);
        } else {
            commands.validate(claimId);
            log.info("Claim {} validated", claim.getClaimNumber());
        }
    }

    private static String join(List<String> parts) {
        String text = String.join("; ", parts);
        return text.length() <= MAX_NOTE_LENGTH ? text : text.substring(0, MAX_NOTE_LENGTH - 1) + "...";
    }

}
