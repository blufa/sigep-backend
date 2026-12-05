CREATE TABLE IF NOT EXISTS projects (
    id                   BIGSERIAL PRIMARY KEY,
    tenant_id            BIGINT       NOT NULL REFERENCES tenants (id),
    title                VARCHAR(255) NOT NULL,
    category             VARCHAR(100),
    region               VARCHAR(100),
    status               VARCHAR(20)  NOT NULL,
    description          TEXT,
    before_photo_asset_id BIGINT REFERENCES content_assets (id),
    after_photo_asset_id  BIGINT REFERENCES content_assets (id),
    funding              VARCHAR(255),
    contractor           VARCHAR(255),
    beneficiaries        VARCHAR(255),
    location             VARCHAR(255),
    sort_order           INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_projects_tenant ON projects (tenant_id);
