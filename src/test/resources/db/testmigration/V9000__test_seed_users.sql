-- Comptes admin/superadmin pour les tests d'intégration uniquement (base Testcontainers jetable,
-- détruite après chaque exécution) — hash de "password", sans rapport avec un environnement réel
-- (voir V6/V13 en prod, qui ne seedent plus aucun identifiant).
INSERT INTO users (tenant_id, username, password_hash, full_name, role, active)
SELECT id, 'admin', '$2a$10$ehtmy0P888hLRzbTsDucUe43tEoH/x9R25Tokqzh0MGeRth89QJuK', 'Administrateur de test', 'ADMIN', TRUE
FROM tenants
WHERE code = 'SNIESM'
ON CONFLICT (username) DO NOTHING;

INSERT INTO users (tenant_id, username, password_hash, full_name, role, active)
VALUES (NULL, 'superadmin', '$2a$10$ehtmy0P888hLRzbTsDucUe43tEoH/x9R25Tokqzh0MGeRth89QJuK', 'Super Administrateur de test', 'SUPER_ADMIN', TRUE)
ON CONFLICT (username) DO NOTHING;
