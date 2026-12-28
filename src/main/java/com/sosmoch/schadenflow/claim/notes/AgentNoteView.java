package com.sosmoch.schadenflow.claim.notes;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgentNoteView(UUID id, UUID agentId, String content, LocalDateTime createdAt) {}
