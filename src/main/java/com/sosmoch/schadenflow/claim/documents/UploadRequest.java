package com.sosmoch.schadenflow.claim.documents;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UploadRequest(@NotBlank @Size(max = 255) String fileName,
                            @NotBlank String mimeType,
                            @Positive long sizeBytes) {}