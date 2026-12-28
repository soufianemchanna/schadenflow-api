CREATE TABLE claim_status_history
(
    id          UUID         NOT NULL,
    claim_id    UUID         NOT NULL,
    from_status VARCHAR(255) NOT NULL,
    to_status   VARCHAR(255) NOT NULL,
    actor_id    UUID,
    actor_role  VARCHAR(255) NOT NULL,
    note        VARCHAR(255),
    created_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_claim_status_history PRIMARY KEY (id),
    CONSTRAINT fk_status_history_claim FOREIGN KEY (claim_id) REFERENCES claims(id)
);

ALTER TABLE agent_notes
    DROP COLUMN deleted_at;