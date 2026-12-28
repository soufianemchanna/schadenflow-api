package com.sosmoch.schadenflow.claim.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DocumentRef(@NotBlank String objectKey,
                          @NotBlank @Size(max = 255) String fileName,
                          @NotBlank String mimeType,
                          @Positive long sizeBytes) {}