package com.sosmoch.schadenflow.claim.query;


import com.sosmoch.schadenflow.claim.documents.ClaimDocumentView;

import java.util.List;

public record ClaimDetailView(ClaimView claim, List<ClaimDocumentView> documents) {}
