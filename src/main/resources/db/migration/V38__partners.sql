CREATE TABLE IF NOT EXISTS partners (
    id            BIGSERIAL PRIMARY KEY,
    tenant_id     BIGINT       NOT NULL REFERENCES tenants (id),
    name          VARCHAR(255) NOT NULL,
    logo_asset_id BIGINT REFERENCES content_assets (id),
    sort_order    INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_partners_tenant ON partners (tenant_id);
