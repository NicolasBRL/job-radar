CREATE TABLE job_posting (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id  BIGINT NOT NULL,
    external_id VARCHAR(100) NOT NULL,
    title       VARCHAR(255) NOT NULL,
    location    TEXT NOT NULL,
    url         TEXT NOT NULL,
    description TEXT NOT NULL,
    published_at TIMESTAMPTZ,

    first_seen_at  TIMESTAMPTZ  NOT NULL,
    last_seen_at  TIMESTAMPTZ  NOT NULL,

    CONSTRAINT uq_job_posting_company_id_external_id UNIQUE (company_id, external_id),
    CONSTRAINT fk_job_posting_company FOREIGN KEY (company_id) REFERENCES company (id)
);