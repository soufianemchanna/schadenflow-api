CREATE SEQUENCE claim_number_seq START WITH 1 INCREMENT BY 1;

ALTER TABLE claims
    ADD COLUMN claim_number VARCHAR(255) NOT NULL;

ALTER TABLE claims
    ADD CONSTRAINT uq_claims_claim_number UNIQUE (claim_number);
ALTER TABLE claims ADD CONSTRAINT claims_resume_status_check CHECK (resume_status in ('SUBMITTED', 'UNDER_REVIEW', 'VALIDATED', 'REJECTED', 'ASSIGNED', 'IN_PROGRESS', 'NEED_MORE_INFO', 'RESOLVED', 'CLOSED'))
