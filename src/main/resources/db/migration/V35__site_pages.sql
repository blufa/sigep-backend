CREATE TABLE IF NOT EXISTS site_pages (
    id        BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT      NOT NULL REFERENCES tenants (id),
    page_key  VARCHAR(50) NOT NULL,
    body      TEXT,
    UNIQUE (tenant_id, page_key)
);
