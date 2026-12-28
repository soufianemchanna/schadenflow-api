package com.sosmoch.schadenflow.claim.internal;

import com.sosmoch.schadenflow.claim.domain.Claim;
import com.sosmoch.schadenflow.claim.ClaimStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class ClaimSpecifications {
    private ClaimSpecifications() {
    }

    static Specification<Claim> filter(UUID clientId, UUID agentId, ClaimStatus status){
            return (root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                if(clientId != null){
                    predicates.add(cb.equal(root.get("insuredClientId"), clientId));
                }
                if(agentId != null){
                    predicates.add(cb.equal(root.get("assignedAgentId"), agentId));
                }
                if(status != null){
                    predicates.add(cb.equal(root.get("status"), status));
                }
                return cb.and(predicates.toArray(Predicate[]::new));
            };
    }
}
