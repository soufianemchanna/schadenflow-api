package com.sosmoch.schadenflow.claim.internal;

import com.sosmoch.schadenflow.claim.domain.Claim;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agent_notes")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AgentNote {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    @ToString.Exclude
    private Claim claim;

    @Column(nullable = false)
    private UUID agentId;

    @Column(nullable = false, length = 2000)
    private String noteContent;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist void onCreate() {createdAt = LocalDateTime.now();}
}
