package com.sosmoch.schadenflow.claim.submission;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.time.Year;

@Component
public class ClaimNumberGenerator {

    private final EntityManager entityManager;

    public ClaimNumberGenerator(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    String next(){
        long seq = ((Number) entityManager.createNativeQuery("SELECT nextval('claim_number_seq')")
                .getSingleResult()).longValue();
        return "CLM-%d-%06d".formatted(Year.now().getValue(), seq);
    }
}
