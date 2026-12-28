package com.sosmoch.schadenflow.claim.web;
import com.sosmoch.schadenflow.claim.documents.DocumentRef;
import com.sosmoch.schadenflow.claim.documents.UploadRequest;
import com.sosmoch.schadenflow.claim.submission.SubmitClaimCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ClaimRequests {
    private ClaimRequests() {}

    public record PrepareUploadsRequest(@NotEmpty @Size(max = 10) List<@Valid UploadRequest> files) {}

    public record SubmitClaimRequest(
            @NotNull UUID claimId,                         // issued by POST /uploads
            @NotNull UUID contractId,
            @NotNull @PastOrPresent LocalDate incidentDate,
            @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotBlank @Size(max = 2000) String description,
            @Size(max = 10) List<@Valid DocumentRef> documents) {

        public SubmitClaimCommand toCommand() {
            return new SubmitClaimCommand(claimId, contractId, incidentDate, amount, description, documents);
        }
    }

    public record ProvideInfoRequest(@Size(max = 2000) String message,
                                     @Size(max = 10) List<@Valid DocumentRef> documents) {}

    public record RequestInfoRequest(@NotBlank @Size(max = 2000) String message) {}

    public record ResolveRequest(@NotBlank @Size(max = 2000) String resolutionNote) {}

    public record AgentIdRequest(@NotNull UUID agentId) {}

    public record NoteRequest(@NotBlank @Size(max = 2000) String content) {}
}
