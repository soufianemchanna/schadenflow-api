package com.sosmoch.schadenflow.claim.documents;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, UUID> {
    List<ClaimDocument> findByClaimIdOrderByUploadedAtAsc(UUID claimId);
    long countByClaimId(UUID claimId);
    boolean existsByObjectKey(String objectKey);

}
