CREATE TABLE IF NOT EXISTS key_figures (
    id         BIGSERIAL PRIMARY KEY,
    tenant_id  BIGINT       NOT NULL REFERENCES tenants (id),
    label      VARCHAR(255) NOT NULL,
    value      VARCHAR(100) NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_key_figures_tenant ON key_figures (tenant_id);
