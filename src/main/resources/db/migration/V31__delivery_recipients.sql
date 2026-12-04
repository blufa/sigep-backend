CREATE TABLE IF NOT EXISTS delivery_recipients (
    id            BIGSERIAL PRIMARY KEY,
    tenant_id     BIGINT       NOT NULL REFERENCES tenants (id),
    name          VARCHAR(255) NOT NULL,
    type          VARCHAR(100),
    location      VARCHAR(255),
    contact_name  VARCHAR(255),
    contact_phone VARCHAR(50),
    active        BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_delivery_recipients_tenant ON delivery_recipients (tenant_id);
