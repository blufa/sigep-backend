ALTER TABLE site_pages ADD COLUMN IF NOT EXISTS image_asset_id BIGINT REFERENCES content_assets (id);
