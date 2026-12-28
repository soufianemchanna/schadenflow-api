CREATE TABLE claim_status_history
(
    id          UUID         NOT NULL,
    claim_id    UUID         NOT NULL,
    from_status VARCHAR(255) NOT NULL,
    to_status   VARCHAR(255) NOT NULL,
    actor_id    UUID,
    note        VARCHAR(255),
    created_at  TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_claim_status_history PRIMARY KEY (id)
);

ALTER TABLE agent_notes
    DROP COLUMN deleted_at;