CREATE TABLE IF NOT EXISTS media_items (
    id         BIGSERIAL PRIMARY KEY,
    tenant_id  BIGINT       NOT NULL REFERENCES tenants (id),
    title      VARCHAR(255) NOT NULL,
    category   VARCHAR(100),
    type       VARCHAR(20)  NOT NULL,
    asset_id   BIGINT REFERENCES content_assets (id),
    video_url  VARCHAR(500),
    sort_order INT          NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_media_items_tenant ON media_items (tenant_id);
