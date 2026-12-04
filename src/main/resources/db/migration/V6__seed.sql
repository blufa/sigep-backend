-- Tenant initial : le Service National des Infrastructures et Équipements Scolaires et Maintenances.
INSERT INTO tenants (name, code, active)
VALUES ('Service National des Infrastructures et Équipements Scolaires et Maintenances', 'SNIESM', TRUE);

-- Le compte administrateur de démarrage n'est plus créé ici : plus aucun identifiant/hash de mot de
-- passe committé dans les migrations (poussées sur git à chaque déploiement). Il est créé
-- directement sur le serveur après déploiement (voir procédure VPS, même principe que
-- lacaeducation) — les tests d'intégration le recréent de leur côté via
-- src/test/resources/db/testmigration.
