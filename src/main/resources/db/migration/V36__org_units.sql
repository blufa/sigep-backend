CREATE TABLE IF NOT EXISTS org_units (
    id           BIGSERIAL PRIMARY KEY,
    tenant_id    BIGINT       NOT NULL REFERENCES tenants (id),
    name         VARCHAR(255) NOT NULL,
    type         VARCHAR(100),
    attributions TEXT,
    parent_id    BIGINT REFERENCES org_units (id),
    sort_order   INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_org_units_tenant ON org_units (tenant_id);
