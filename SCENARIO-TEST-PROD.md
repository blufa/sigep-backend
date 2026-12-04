# Scénario de test — déploiement prod

À exécuter après le push de cette mise à jour (modules Stock, Bons de livraison, Destinataires,
rendu PDF mobile, numérotation des bons, retrait des identifiants seedés).

## 0. Prérequis avant de commencer

- `PUBLIC_FRONTEND_BASE_URL` doit pointer vers le vrai domaine en prod (pas `localhost`) — sinon les
  QR générés ne s'ouvriront jamais sur un vrai téléphone.
- Identifiants NimbaSMS configurés en prod (sinon le SMS de confirmation de livraison est
  silencieusement journalisé mais jamais envoyé — non bloquant, juste à savoir).
- **Important — comptes admin/superadmin** : les migrations `V6__seed.sql` et
  `V13__super_admin.sql` ne créent plus ces comptes (leur hash de mot de passe ne doit plus être
  committé sur git). Sur un environnement où ces migrations ont déjà tourné, Flyway va détecter un
  changement de checksum sur ces deux fichiers : lancer `./mvnw flyway:repair` (ou l'équivalent CLI
  Flyway) contre la base avant de redémarrer l'appli, sinon le démarrage échoue à la validation. Sur
  un environnement neuf, créer les comptes admin/superadmin directement en base après le premier
  démarrage (comme pour lacaeducation).

## 1. Branding (Paramètres)

1. Se connecter en ADMIN → **Paramètres**.
2. Vérifier/renseigner le nom du ministère et du service, uploader un logo si pas déjà fait.
3. ✅ Le logo s'affiche dans l'aperçu de la page.

## 2. Référentiel Stock

1. **Stock → Articles** : créer un article (ex. "Table-banc 2 places"), catégorie libre (ex.
   "Mobilier"), unité "unité", conditionnement "carton" / quantité 20.
2. **Stock → Entrepôts** : créer un entrepôt.
3. **Stock → Mouvements** : créer une entrée pour cet article avec "Nombre de cartons" = 3 →
   ✅ la quantité se calcule automatiquement à 60.
4. Cocher l'article dans la liste → bouton **"Étiquettes QR"** → vérifier l'aperçu (logo dynamique
   si configuré, sinon SNIESM par défaut).
5. **Avec un vrai téléphone** : scanner le QR de l'étiquette → ✅ doit ouvrir l'appli sur `/stock`,
   onglet Mouvements, avec l'article déjà sélectionné (demande de connexion d'abord si besoin).
6. Tenter de supprimer cet article (qui a maintenant un mouvement lié) → ✅ message de refus
   ("désactivez-le plutôt").
7. Créer un 2e article sans mouvement → le supprimer → ✅ suppression acceptée.

## 3. Destinataires

1. **Destinataires** : créer une école (ex. "École primaire de Kankan-centre", type "École
   primaire", avec un numéro de téléphone de test réellement consultable).

## 4. Bon de livraison — le test le plus important

1. **Livraisons → Nouveau bon** : choisir l'entrepôt, sélectionner le destinataire créé à l'étape 3
   (nom/contact/téléphone se remplissent automatiquement), ajouter la ligne article, fixer "Nombre
   de colis" à 3.
2. Valider → le PDF s'ouvre en aperçu.
3. ✅ Sur le PDF : en-tête avec le bon logo/ministère/service, numéro au format
   `<CODE>-<année>-<0001>` (ex. "SNIESM-2026-0001"), tableau des lignes, QR + bloc confirmation, 3
   blocs signature, puis une page d'étiquettes colis (3 étiquettes, grille 2×2).
4. ✅ **Vérifier sur le téléphone du numéro destinataire** : un SMS doit arriver avec le lien de
   confirmation.
5. **Avec un vrai téléphone** : scanner le QR du bon (ou ouvrir le lien reçu par SMS) → ✅ doit
   ouvrir la page publique de confirmation (sans connexion).
6. Remplir les quantités reçues identiques à l'expédition, signer, valider → ✅ statut passe à
   "Confirmée".
7. Recommencer avec un 2e bon, mais indiquer une quantité reçue différente → ✅ statut passe à
   "Écart signalé".
8. Rescanner un QR déjà confirmé → ✅ message "déjà confirmé", pas de double soumission possible.
9. ✅ Dans la liste des bons, le numéro affiché est bien le format `SNIESM-2026-000X`, pas un simple
   entier.

## 5. Aperçu PDF sur mobile/tablette (bug corrigé)

1. Sur un téléphone/tablette : ouvrir **Cartes de visite**, prévisualiser une carte → ✅ recto ET
   verso doivent s'afficher (boutons Recto/Verso qui font défiler).
2. Même vérification sur l'aperçu d'un **bon de livraison** et d'un **PV de réunion** depuis
   mobile/tablette.

## 6. Régression rapide

1. Vérifier qu'une livraison déjà existante (créée avant cette mise à jour) s'affiche toujours
   correctement (champ "nombre de colis" à 1 par défaut, numéro généré rétroactivement à partir de
   son id).
2. Vérifier que les autres PDF (badges, rapport mensuel) n'ont pas changé d'aspect.
3. Se connecter avec les comptes admin/superadmin (créés manuellement en base si environnement
   neuf) → ✅ connexion OK, accès normal.
