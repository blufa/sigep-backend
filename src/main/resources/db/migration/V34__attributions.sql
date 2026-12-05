CREATE TABLE IF NOT EXISTS attributions (
    id          BIGSERIAL PRIMARY KEY,
    tenant_id   BIGINT       NOT NULL REFERENCES tenants (id),
    sort_order  INT          NOT NULL DEFAULT 0,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    key_points  TEXT
);

CREATE INDEX IF NOT EXISTS idx_attributions_tenant ON attributions (tenant_id);
