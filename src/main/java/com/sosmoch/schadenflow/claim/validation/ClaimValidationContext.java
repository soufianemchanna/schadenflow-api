package com.sosmoch.schadenflow.claim.validation;

import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.insuredclient.dto.ContractView;

record ClaimValidationContext(Claim claim, ContractView contract, long documentCount) {
}
