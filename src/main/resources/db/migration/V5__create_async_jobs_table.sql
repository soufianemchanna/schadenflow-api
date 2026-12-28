CREATE TABLE async_jobs
(
    id            UUID    NOT NULL,
    status        VARCHAR(255),
    success_count INTEGER NOT NULL,
    total_count   INTEGER NOT NULL,
    errors_json   OID,
    started_at    TIMESTAMPTZ,
    finished_at   TIMESTAMPTZ,
    CONSTRAINT pk_async_jobs PRIMARY KEY (id)
);