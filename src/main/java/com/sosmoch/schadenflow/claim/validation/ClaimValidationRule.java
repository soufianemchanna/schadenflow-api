package com.sosmoch.schadenflow.claim.validation;


interface ClaimValidationRule {
    ValidationResult evaluate(ClaimValidationContext ctx);
}
