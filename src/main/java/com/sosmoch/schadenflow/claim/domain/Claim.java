package com.sosmoch.schadenflow.claim.domain;


import com.sosmoch.schadenflow.claim.*;
import com.sosmoch.schadenflow.claim.exceptions.InvalidClaimTransitionException;
import com.sosmoch.schadenflow.claim.ClaimDomainEvent;
import com.sosmoch.schadenflow.core.database.SoftDeletable;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.domain.AfterDomainEventPublication;
import org.springframework.data.domain.DomainEvents;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "claims")
@SQLDelete(sql = "UPDATE claims SET deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Claim extends SoftDeletable {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID insuredClientId;

    @Column(name = "claim_number", updatable = false)
    private String claimNumber;

    @Version
    private Long version;

    @Column(nullable = false)
    private UUID contractId;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(length = 2000, nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter(AccessLevel.NONE)
    private ClaimStatus status;

    @Enumerated(EnumType.STRING)
    private ClaimStatus resumeStatus;

    private UUID assignedAgentId;
    private LocalDateTime assignedAt;


    @Column(length = 2000)
    private String rejectionReason;

    @Column(length = 2000)
    private String resolutionReason;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private LocalDate incidentDate;

    private LocalDateTime resolvedAt;

    @Transient
    @Getter(AccessLevel.NONE)
    private final transient List<ClaimDomainEvent> domainEvents = new ArrayList<>();

    // -- creation
    public static Claim submit(UUID id,UUID clientId, UUID contractId,
                               String claimNumber, LocalDate incidentDate, BigDecimal amount,
                               String description){
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(clientId, "clientId must not be null");
        Objects.requireNonNull(contractId, "contractId must not be null");
        Objects.requireNonNull(incidentDate, "incidentDate must not be null");
        requireText(description, "description must not be null or empty");
        requireText(claimNumber, "claimNumber must not be null or empty");

        LocalDateTime now = LocalDateTime.now();
        Claim claim = new Claim();

        claim.id = id;
        claim.insuredClientId = clientId;
        claim.contractId = contractId;
        claim.claimNumber = claimNumber;
        claim.incidentDate = incidentDate;
        claim.amount = amount;
        claim.description = description;
        claim.status = ClaimStatus.SUBMITTED;
        claim.submittedAt = now;
        claim.updatedAt = now;
        claim.registerEvent(new ClaimSubmitted(claim.id, claim.claimNumber, claim.insuredClientId, now));
        return claim;
    }

    // -- transitions

    public void startReview(){
        moveTo(ClaimStatus.UNDER_REVIEW);
    }

    public void validate(){
        moveTo(ClaimStatus.VALIDATED);
        registerEvent(new ClaimValidated(id, claimNumber, insuredClientId, LocalDateTime.now()));
    }

    public void reject(String reason){
        requireText(reason, "rejection reason");
        moveTo(ClaimStatus.REJECTED);
        rejectionReason = reason;
        registerEvent(new ClaimRejected(id, claimNumber, insuredClientId, reason, LocalDateTime.now()));
    }

    public void assign(UUID agentId){
        Objects.requireNonNull(agentId, "agentId must not be null");
        moveTo(ClaimStatus.ASSIGNED);
        assignedAgentId = agentId;
        assignedAt = LocalDateTime.now();
        registerEvent(new ClaimAssigned(id, claimNumber, insuredClientId, agentId, LocalDateTime.now()));
    }

    public void reassign(UUID newAgentId) {
        Objects.requireNonNull(newAgentId, "newAgentId");
        boolean reassignable = assignedAgentId != null
                && (status == ClaimStatus.ASSIGNED || status == ClaimStatus.IN_PROGRESS || status == ClaimStatus.NEED_MORE_INFO);
        if (!reassignable || newAgentId.equals(assignedAgentId)) {
            throw InvalidClaimTransitionException.forAction(id, status, "reassign");
        }
        UUID previous = this.assignedAgentId;
        this.assignedAgentId = newAgentId;
        this.assignedAt = LocalDateTime.now();
        this.updatedAt = this.assignedAt;
        registerEvent(new ClaimReassigned(id, claimNumber, insuredClientId, previous, newAgentId, updatedAt));
    }

    public void start(){
        moveTo(ClaimStatus.IN_PROGRESS);
    }

    public void requestMoreInfo(String message){
        requireText(message, "message");
        ClaimStatus from = this.status;
        moveTo(ClaimStatus.NEED_MORE_INFO);
        this.resumeStatus = from;
        registerEvent(new ClaimInfoRequested(id, claimNumber, insuredClientId, assignedAgentId, message, LocalDateTime.now()));
    }

    public void provideInfo(){
        ClaimStatus resumeTo = this.resumeStatus;
        if(status != ClaimStatus.NEED_MORE_INFO || resumeTo == null){
            throw InvalidClaimTransitionException.forAction(id, status, "provideInfo");
        }
        moveTo(resumeTo);
        this.resumeStatus = null;
        registerEvent(new ClaimInfoProvided(id, claimNumber, insuredClientId, assignedAgentId, resumeTo, LocalDateTime.now()));
    }

    public void resolve(String reason){
        requireText(reason, "resolution reason");
        moveTo(ClaimStatus.RESOLVED);
        this.resolutionReason = reason;
        this.resolvedAt = LocalDateTime.now();
        registerEvent(new ClaimResolved(id, claimNumber, insuredClientId, assignedAgentId, LocalDateTime.now()));
    }

    public void close(boolean automatic) {
        moveTo(ClaimStatus.CLOSED);
        registerEvent(new ClaimClosed(id, claimNumber, insuredClientId, automatic, LocalDateTime.now()));
    }
    // helper methods
    private void moveTo(ClaimStatus target){
        if(!status.canTransitionTo(target)){
            throw InvalidClaimTransitionException.of(id, status, target);
        }
        this.status = target;
        this.updatedAt = LocalDateTime.now();
    }

    private void registerEvent(ClaimDomainEvent event){
        domainEvents.add(event);
    }

    @DomainEvents
    protected Collection<ClaimDomainEvent> domainEvents(){
        return Collections.unmodifiableList(domainEvents);
    }

    @AfterDomainEventPublication
    protected void clearDomainEvents(){
        domainEvents.clear();
    }

    private static void requireText(String value, String field){
        if(value == null || value.isBlank()) throw new IllegalArgumentException("Field %s must not be blank".formatted(field));
    }

    @PrePersist void onCreate() {
        submittedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if(status == null) status = ClaimStatus.SUBMITTED;
    }

    @PreUpdate void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


}
