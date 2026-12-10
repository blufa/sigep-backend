-- Personnalisation par employé des éléments visuels de la carte de visite (QR code, filigrane,
-- logo) — demande du DG (pas de QR/filigrane sur sa carte, d'autres employés veulent leur propre
-- logo à la place du sigle SNIESM par défaut).
CREATE TABLE business_card_settings (
    id                    BIGSERIAL PRIMARY KEY,
    tenant_id             BIGINT  NOT NULL REFERENCES tenants (id),
    employee_id           BIGINT  NOT NULL UNIQUE REFERENCES employees (id),
    show_qr_code          BOOLEAN NOT NULL DEFAULT TRUE,
    show_watermark        BOOLEAN NOT NULL DEFAULT TRUE,
    custom_logo_asset_id  BIGINT  REFERENCES content_assets (id)
);

CREATE INDEX idx_business_card_settings_tenant ON business_card_settings (tenant_id);
