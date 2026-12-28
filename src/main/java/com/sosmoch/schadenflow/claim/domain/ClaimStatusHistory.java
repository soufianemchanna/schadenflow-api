package com.sosmoch.schadenflow.claim.internal;


import com.sosmoch.schadenflow.claim.ClaimStatus;
import jakarta.persistence.*;
import lombok.*;
import com.sosmoch.schadenflow.core.identity.Performers;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "claim_status_history")
@Immutable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class ClaimStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private UUID claimId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ClaimStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private ClaimStatus toStatus;

    @Column(updatable = false)
    private UUID actorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Performers actorRole;
    @Column(length = 2000, updatable = false)
    private String note;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static ClaimStatusHistory of(UUID claimId, ClaimStatus from, ClaimStatus to,
                                        UUID actorId, Performers actorRole, String note){
        ClaimStatusHistory history = new ClaimStatusHistory();
        history.claimId = claimId;
        history.fromStatus = from;
        history.toStatus = to;
        history.actorId = actorId;
        history.actorRole = actorRole;
        history.note = note;
        return history;
    }

    @PrePersist void onCreate() {createdAt = LocalDateTime.now();}
}
