CREATE TABLE IF NOT EXISTS articles (
    id              BIGSERIAL PRIMARY KEY,
    tenant_id       BIGINT       NOT NULL REFERENCES tenants (id),
    title           VARCHAR(255) NOT NULL,
    slug            VARCHAR(255) NOT NULL,
    category        VARCHAR(100),
    excerpt         TEXT,
    body            TEXT,
    cover_asset_id  BIGINT REFERENCES content_assets (id),
    published_at    DATE,
    published       BOOLEAN      NOT NULL DEFAULT false,
    UNIQUE (tenant_id, slug)
);

CREATE INDEX IF NOT EXISTS idx_articles_tenant ON articles (tenant_id);
