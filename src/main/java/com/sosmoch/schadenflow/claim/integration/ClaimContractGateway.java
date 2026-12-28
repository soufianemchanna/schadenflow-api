package com.sosmoch.schadenflow.claim.integration;


import com.sosmoch.schadenflow.insuredclient.ContractFacade;
import com.sosmoch.schadenflow.insuredclient.dto.ContractView;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ClaimContractGateway {
    private final ContractFacade contractFacade;

    public ClaimContractGateway(ContractFacade contractFacade) {
        this.contractFacade = contractFacade;
    }

    /** Submission time: ownership (and whatever else the contract module enforces). Throws if invalid. */
    public ContractView validateForSubmission(UUID contractId, UUID insuredClientId) {
        return contractFacade.validateContractForClaim(contractId, insuredClientId);
    }

    public Optional<ContractView> find(UUID contractId) {
        return contractFacade.findContract(contractId);
    }

    /** Validation time: current contract data for the rule chain, and productType for step 4. */
    public ContractView get(UUID contractId) {
        return contractFacade.getContract(contractId);
    }
}
