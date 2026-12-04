-- Un SUPER_ADMIN n'est rattaché à aucun service (tenant) : il les administre tous.
ALTER TABLE users ALTER COLUMN tenant_id DROP NOT NULL;
