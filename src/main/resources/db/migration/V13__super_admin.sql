-- Un SUPER_ADMIN n'est rattaché à aucun service (tenant) : il les administre tous.
ALTER TABLE users ALTER COLUMN tenant_id DROP NOT NULL;

-- Le compte super-administrateur de démarrage n'est plus créé ici : plus aucun identifiant/hash de
-- mot de passe committé dans les migrations. Créé directement sur le serveur après déploiement (voir
-- V6) — les tests d'intégration le recréent via src/test/resources/db/testmigration.
