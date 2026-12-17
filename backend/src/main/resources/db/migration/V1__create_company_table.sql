CREATE TABLE company (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    ats         VARCHAR(20)  NOT NULL,
    slug        VARCHAR(100) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT ck_company_ats CHECK (ats IN ('GREENHOUSE', 'ASHBY', 'LEVER')),
    CONSTRAINT uq_company_ats_slug UNIQUE (ats, slug)
);