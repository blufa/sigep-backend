CREATE TABLE IF NOT EXISTS team_members (
    id             BIGSERIAL PRIMARY KEY,
    tenant_id      BIGINT       NOT NULL REFERENCES tenants (id),
    name           VARCHAR(255) NOT NULL,
    role           VARCHAR(255),
    photo_asset_id BIGINT REFERENCES content_assets (id),
    quote          TEXT,
    sort_order     INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_team_members_tenant ON team_members (tenant_id);
