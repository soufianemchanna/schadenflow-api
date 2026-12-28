package com.sosmoch.schadenflow.claim.validation;

import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import com.sosmoch.schadenflow.claim.domain.ClaimRepository;
import com.sosmoch.schadenflow.insuredclient.dto.ContractView;
import com.sosmoch.schadenflow.insuredclient.enums.ContractStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.sosmoch.schadenflow.claim.validation.ValidationResult.pass;
import static com.sosmoch.schadenflow.claim.validation.ValidationResult.reject;
import static com.sosmoch.schadenflow.claim.validation.ValidationResult.needInfo;
@Slf4j
final class ClaimValidationRules {
    private ClaimValidationRules() {}

    @Component
    @Order(10)
    static class ContractActiveRule implements ClaimValidationRule {
        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx){
            ContractStatus status = ctx.contract().status();
            return status == ContractStatus.ACTIVE
                    ? pass()
                    : reject("CONTRACT_NOT_ACTIVE", "The contract is not active (status: " + status + ")");
        }
    }

    @Component
    @Order(20)
    static class IncidentDateRule implements ClaimValidationRule{
        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx){
            Claim claim = ctx.claim();
            return claim.getIncidentDate().isAfter(claim.getSubmittedAt().toLocalDate())
                    ? reject("INCIDENT_IN_FUTURE", "The incident date cannot be in the future")
                    : pass();
        }
    }

    @Component
    @Order(30)
    static class CoverageWindowRule implements ClaimValidationRule {
        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx) {
            LocalDate incident = ctx.claim().getIncidentDate();
            ContractView contract = ctx.contract();
            boolean beforeStart = incident.isBefore(contract.startDate());
            boolean afterEnd = contract.endDate() != null && incident.isAfter(contract.endDate());
            if (!beforeStart && !afterEnd) return pass();
            return reject("OUTSIDE_COVERAGE",
                    "The incident date %s is outside the contract coverage period (%s to %s)".formatted(
                            incident, contract.startDate(),
                            contract.endDate() == null ? "open-ended" : contract.endDate()));
        }
    }

    @Component
    @Order(40)
    static class DeclarationDeadlineRule implements ClaimValidationRule{
        private final int maxDays;

        DeclarationDeadlineRule(@Value("${claims.declaration-deadline-days:30}") int maxDays) {
            this.maxDays = maxDays;
        }
        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx){
            long days = ChronoUnit.DAYS.between(ctx.claim().getIncidentDate(), ctx.claim().getSubmittedAt().toLocalDate());
            return days > maxDays
                    ? reject("DECLARATION_TOO_LATE",
                    "Claims must be declared within %d days of the incident (declared after %d days)".formatted(maxDays, days))
                    : pass();
        }
    }

    /** TODO: This rule such a trade-off bcs a client can have two claims at same day and amount so maybe in futur return a needInfo to confirm that isn't duplicated **/
    @Component
    @Order(50)
    static class DuplicateClaimRule implements ClaimValidationRule {
        private final ClaimRepository claims;

        DuplicateClaimRule(ClaimRepository claims) { this.claims = claims; }

        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx) {
            Claim claim = ctx.claim();
            if (claim.getAmount() == null) return pass();
            List<String> duplicates = claims.findDuplicateClaimNumbers(claim.getContractId(),
                    claim.getIncidentDate(), claim.getAmount(), claim.getId(), ClaimStatus.REJECTED);
            return duplicates.isEmpty()
                    ? pass()
                    : reject("DUPLICATE_CLAIM", "This looks like a duplicate of claim " + duplicates.get(0));
        }
    }

    @Component
    @Order(60)
    static class RequiredDocumentsRule implements ClaimValidationRule {
        private final int minDocuments;

        RequiredDocumentsRule(@Value("${claims.validation.min-documents:1}") int minDocuments) {
            this.minDocuments = minDocuments;
        }

        @Override
        public ValidationResult evaluate(ClaimValidationContext ctx) {
            return ctx.documentCount() >= minDocuments
                    ? pass()
                    : needInfo("DOCUMENTS_MISSING",
                    "Please upload at least %d supporting document(s), such as photos, a report or an estimate"
                    .formatted(minDocuments));
        }
    }
}
