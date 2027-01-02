-- indexes for claim search
CREATE INDEX idx_claims_agent_status         ON claims (assigned_agent_id, status)        WHERE deleted_at IS NULL;
CREATE INDEX idx_claims_client_submitted     ON claims (insured_client_id, submitted_at DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_claims_status_submitted     ON claims (status, submitted_at)             WHERE deleted_at IS NULL;  -- retry of VALIDATED claims
CREATE INDEX idx_claims_status_resolved_at   ON claims (status, resolved_at)              WHERE deleted_at IS NULL;  -- auto-close

CREATE UNIQUE INDEX uq_claim_documents_object_key ON claim_documents (object_key)        WHERE deleted_at IS NULL;
CREATE INDEX idx_claim_documents_claim       ON claim_documents (claim_id)                WHERE deleted_at IS NULL;

CREATE INDEX idx_agent_notes_claim           ON agent_notes (claim_id, created_at);       -- no deleted_at since V13
CREATE INDEX idx_claim_history_claim         ON claim_status_history (claim_id, created_at);

CREATE INDEX idx_notifications_claim ON notifications(claim_id);
CREATE INDEX idx_notifications_user ON notifications(recipient_id);