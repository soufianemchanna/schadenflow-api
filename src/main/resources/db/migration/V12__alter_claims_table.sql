ALTER TABLE claims
    ADD claim_number VARCHAR(255);

ALTER TABLE claims
    ADD resolution_reason VARCHAR(255);

ALTER TABLE claims
    ADD resolved_at TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE claims
    ADD resume_status VARCHAR(255);

ALTER TABLE claims
    ADD title VARCHAR(255);

ALTER TABLE claims
    ADD version BIGINT;

ALTER TABLE claims
    ALTER COLUMN title SET NOT NULL;