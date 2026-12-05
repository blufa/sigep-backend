CREATE TABLE IF NOT EXISTS contact_submissions (
    id          BIGSERIAL PRIMARY KEY,
    tenant_id   BIGINT       NOT NULL REFERENCES tenants (id),
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255),
    phone       VARCHAR(50),
    subject     VARCHAR(255),
    message     TEXT,
    received_at TIMESTAMPTZ  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_contact_submissions_tenant ON contact_submissions (tenant_id);
