CREATE TABLE IF NOT EXISTS documents (
    id            BIGSERIAL PRIMARY KEY,
    tenant_id     BIGINT       NOT NULL REFERENCES tenants (id),
    title         VARCHAR(255) NOT NULL,
    category      VARCHAR(100),
    file_asset_id BIGINT       NOT NULL REFERENCES content_assets (id),
    published_at  DATE
);

CREATE INDEX IF NOT EXISTS idx_documents_tenant ON documents (tenant_id);
