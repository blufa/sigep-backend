CREATE TABLE IF NOT EXISTS content_assets (
    id           BIGSERIAL PRIMARY KEY,
    tenant_id    BIGINT NOT NULL REFERENCES tenants (id),
    content      BYTEA  NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    filename     VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_content_assets_tenant ON content_assets (tenant_id);
