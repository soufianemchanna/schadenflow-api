package com.sosmoch.schadenflow.claim.documents;


import java.util.List;
import java.util.UUID;

public record PreparedUploads(UUID claimId, List<UploadTarget> files) {}