package com.sosmoch.schadenflow.claim.documents;

import java.time.LocalDateTime;
import java.util.UUID;

public record ClaimDocumentView(UUID id, String fileName, String mimeType, Long sizeBytes,
                                LocalDateTime uploadedAt, String downloadUrl) {}