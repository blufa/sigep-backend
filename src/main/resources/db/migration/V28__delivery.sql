CREATE TABLE deliveries (
    id                       BIGSERIAL PRIMARY KEY,
    tenant_id                BIGINT      NOT NULL REFERENCES tenants (id),
    warehouse_id             BIGINT      NOT NULL REFERENCES warehouses (id),
    destination_name         VARCHAR(255) NOT NULL,
    destination_contact      VARCHAR(255),
    destination_phone        VARCHAR(30),
    status                   VARCHAR(20) NOT NULL DEFAULT 'EN_TRANSIT',
    confirmation_token       VARCHAR(64) NOT NULL UNIQUE,
    signature_receptionnaire TEXT,
    recipient_name           VARCHAR(255),
    discrepancy_note         TEXT,
    created_at               TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirmed_at             TIMESTAMPTZ
);

CREATE INDEX idx_deliveries_tenant ON deliveries (tenant_id);
CREATE INDEX idx_deliveries_status ON deliveries (status);

CREATE TABLE delivery_lines (
    id                BIGSERIAL PRIMARY KEY,
    delivery_id       BIGINT  NOT NULL REFERENCES deliveries (id) ON DELETE CASCADE,
    item_id           BIGINT  NOT NULL REFERENCES stock_items (id),
    quantity_shipped  INT     NOT NULL,
    quantity_received INT
);

CREATE INDEX idx_delivery_lines_delivery ON delivery_lines (delivery_id);
