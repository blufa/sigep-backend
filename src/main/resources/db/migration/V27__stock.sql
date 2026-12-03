CREATE TABLE stock_items (
    id         BIGSERIAL PRIMARY KEY,
    tenant_id  BIGINT       NOT NULL REFERENCES tenants (id),
    name       VARCHAR(200) NOT NULL,
    category   VARCHAR(20)  NOT NULL,
    unit       VARCHAR(50),
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_stock_items_tenant ON stock_items (tenant_id);

CREATE TABLE warehouses (
    id         BIGSERIAL PRIMARY KEY,
    tenant_id  BIGINT       NOT NULL REFERENCES tenants (id),
    name       VARCHAR(200) NOT NULL,
    location   VARCHAR(255),
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_warehouses_tenant ON warehouses (tenant_id);

CREATE TABLE stock_movements (
    id            BIGSERIAL PRIMARY KEY,
    tenant_id     BIGINT      NOT NULL REFERENCES tenants (id),
    warehouse_id  BIGINT      NOT NULL REFERENCES warehouses (id),
    item_id       BIGINT      NOT NULL REFERENCES stock_items (id),
    direction     VARCHAR(10) NOT NULL,
    quantity      INT         NOT NULL,
    movement_date DATE        NOT NULL,
    reference     VARCHAR(100),
    note          VARCHAR(255),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_stock_movements_tenant ON stock_movements (tenant_id);
CREATE INDEX idx_stock_movements_item_warehouse ON stock_movements (item_id, warehouse_id, direction);
