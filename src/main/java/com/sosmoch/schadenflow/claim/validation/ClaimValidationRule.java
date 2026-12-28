package com.sosmoch.schadenflow.claim.internal;

interface ClaimValidationRule {
    ValidationResult evaluate(ClaimValidationContext ctx);
}
