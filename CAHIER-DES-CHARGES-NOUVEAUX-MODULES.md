# Cahier des charges — Nouveaux modules SIGEP (SNIESM)

Ce document couvre les 4 nouveaux modules demandés par le DG, dans l'ordre où ils ont été exprimés.
Chaque module reprend : contexte/objectif, fonctionnalités, modèle de données proposé, rôles, et
points d'attention techniques — cohérents avec l'architecture existante de SIGEP (Spring Boot
hexagonal/modulith, multi-tenant par `tenant_id`, SMS via NimbaSMS, QR codes via zxing, signatures
électroniques déjà utilisées pour les PV de réunion).

Le **module 2 (Stocks et distribution)** est détaillé plus loin avec identification des besoins,
découpage fonctionnel précis, et c'est celui dont l'implémentation démarre dans ce document.

---

## Module 1 — Suivi des Chantiers d'Infrastructures Scolaires (Construction & Rénovation)

### Contexte et objectif

Le SNIESM finance et supervise des chantiers de construction ou de rénovation d'écoles sur tout le
territoire (Conakry et intérieur du pays). Aujourd'hui, le suivi de l'avancement de ces chantiers
n'est pas centralisé : il faut un outil pour que les ingénieurs du SNIESM puissent documenter
l'état d'avancement physique de chaque chantier, avec preuve photographique et géolocalisation.

### Fonctionnalités

- **Fiche chantier** : nom/référence du chantier, école concernée, type de travaux (construction
  neuve / rénovation / extension), localisation GPS (latitude/longitude, saisie manuelle ou capturée
  depuis le mobile de l'ingénieur), entreprise prestataire (nom, contact), date de démarrage, date de
  fin prévue, budget alloué (optionnel).
- **Suivi d'avancement** : une entrée d'avancement par visite de terrain, avec taux d'avancement
  physique (0-100 %), date de la visite, ingénieur ayant fait la visite, commentaire libre.
- **Photos avant/après** : téléversement de plusieurs photos par entrée d'avancement (horodatées,
  géolocalisées si l'appareil le permet), pour comparer visuellement l'état du chantier dans le
  temps — pas seulement un "avant/après" global, mais un historique photo à chaque étape.
- **Liste des chantiers** : filtrable par région/statut (en cours, terminé, en retard — calculé en
  comparant la date de fin prévue à la date du jour et au taux d'avancement), avec indicateur visuel
  de retard.
- **Rapport chantier** (PDF) : fiche imprimable d'un chantier avec sa dernière photo et son
  historique d'avancement, pour présentation en réunion de direction.

### Modèle de données (proposé)

- `Chantier` : id, tenantId, reference, ecoleNom (texte libre — pas d'entité École formalisée dans
  SIGEP aujourd'hui), typeTravaux (CONSTRUCTION / RENOVATION / EXTENSION), latitude, longitude,
  entreprisePrestataire, contactEntreprise, dateDebut, dateFinPrevue, budget, statut (EN_COURS /
  TERMINE / SUSPENDU), createdAt.
- `AvancementChantier` : id, chantierId, tauxAvancement (0-100), dateVisite, ingenieurEmployeeId
  (lien vers `staff.Employee`), commentaire, createdAt.
- `PhotoChantier` : id, avancementId, contenu (binaire), contentType, legende, createdAt.

### Rôles

- Ingénieur SNIESM (compte `AGENT` existant) : crée les entrées d'avancement sur les chantiers qui
  lui sont assignés, téléverse les photos depuis le terrain.
- ADMIN/DG : crée les fiches chantier, consulte tous les chantiers, génère les rapports.

### Points d'attention

- **Connectivité terrain** : les chantiers sont souvent en zone rurale avec réseau instable. Comme
  pour la collecte de données patrimoine scolaire (voir `prompt-claude-design-infrastructures-scolaires.md`),
  il faudra prévoir un mode de saisie tolérant aux coupures (sauvegarde locale côté navigateur/app
  mobile avant synchronisation), au moins pour le téléversement des photos qui sont volumineuses.
- Les photos doivent être compressées/redimensionnées à l'upload (même traitement que les photos
  employé déjà en place) pour ne pas saturer le stockage.

---

## Module 2 — Gestion des Stocks et Distribution des Équipements (Tables-bancs, Manuels, Kits)

Voir section détaillée ci-dessous (« Module 2 — Détail et implémentation »).

---

## Module 3 — Gestion des Tickets de Maintenance d'Urgence (Alertes Écoles)

### Contexte et objectif

Quand une école signale un problème urgent (toiture arrachée, fuite d'eau, mur fissuré...), le
SNIESM doit pouvoir réagir vite : enregistrer l'alerte, l'assigner à un technicien, suivre
l'intervention jusqu'à sa clôture, et informer l'école par SMS une fois réparé.

### Fonctionnalités

- **Création d'un ticket** : école concernée (texte libre), description du problème, catégorie
  (toiture / eau-assainissement / structure-mur / électricité / autre), niveau d'urgence (CRITIQUE /
  MOYEN / FAIBLE), contact de l'école (téléphone — pour le SMS de clôture), photo du problème
  (optionnelle).
- **Assignation** : le DG assigne le ticket à un technicien du service (employé SNIESM).
- **Suivi d'intervention** : changement de statut (NOUVEAU → ASSIGNE → EN_COURS → CLOTURE),
  commentaires d'avancement, coût de l'intervention (matériaux + main d'œuvre), date de clôture.
- **SMS automatique de clôture** : dès que le ticket passe à CLOTURE, un SMS est envoyé (via
  NimbaSMS, déjà en place) au contact de l'école indiqué sur le ticket, confirmant la réparation.
- **Tableau des tickets** : filtrable par urgence/statut/technicien, avec mise en avant visuelle des
  tickets CRITIQUE non traités depuis plus de X heures (SLA à définir avec le DG).

### Modèle de données (proposé)

- `Ticket` : id, tenantId, ecoleNom, contactTelephone, categorie, description, urgence (CRITIQUE /
  MOYEN / FAIBLE), statut (NOUVEAU / ASSIGNE / EN_COURS / CLOTURE), technicienEmployeeId (nullable
  tant que non assigné), cout (nullable), createdAt, assignedAt, closedAt.
- `TicketPhoto` : id, ticketId, contenu, contentType, createdAt.
- `TicketCommentaire` : id, ticketId, auteurEmployeeId, texte, createdAt — fil de suivi de
  l'intervention (facultatif en V1, utile pour la traçabilité).

### Rôles

- Toute personne avec accès à l'app peut créer un ticket (ex. un agent qui relaie un appel d'école).
- DG/ADMIN : assigne les tickets, voit tous les tickets.
- Technicien assigné : met à jour le statut et le coût de son ticket.

### Points d'attention

- Comme pour les SMS d'absence et de convocation de réunion, le SMS de clôture doit utiliser le
  même `SmsUseCases` déjà en place (pas de nouvelle intégration SMS à faire).
- Question ouverte pour le DG : qui peut créer un ticket pour une école qui n'a pas de compte dans
  SIGEP ? Deux options possibles — (a) un agent SNIESM crée le ticket après un appel téléphonique de
  l'école (le plus simple, pas de nouveau compte à créer), ou (b) une page publique de signalement
  (comme la page de vérification de badge déjà publique) où l'école saisit directement son
  signalement sans compte. Recommandation : commencer par (a), ajouter (b) plus tard si le besoin
  de signalement direct par les écoles se confirme.

---

## Module 4 — Tableau de Bord Décisionnel (Cartographie Nationale)

### Contexte et objectif

Le DG doit pouvoir présenter des chiffres clairs au Ministre lors des réunions de cabinet : un
écran de synthèse, pas des tableaux bruts. Ce module n'introduit pas de nouvelles données — il
agrège celles des autres modules (chantiers, stocks, tickets, présence déjà existante) dans une vue
exécutive.

### Fonctionnalités

- **Statistiques en temps réel** :
  - Nombre d'écoles réhabilitées/construites par région (agrégé depuis le module Chantiers — nécessite
    de rattacher chaque chantier à une région, pas seulement un nom d'école en texte libre : à
    reconsidérer dans le modèle du module 1 si ce tableau de bord est prioritaire).
  - Stock de tables-bancs (et autres équipements) disponibles par entrepôt (module Stocks).
  - Taux de présence du personnel (déjà calculé par le module Attendance existant — `AttendanceSummary`).
  - Tickets de maintenance ouverts/clôturés, par urgence (module Tickets).
- **Carte nationale** : carte de la Guinée avec un indicateur par région (ex. nombre de chantiers en
  cours, ou taux d'avancement moyen), dans l'esprit de la carte par niveau de besoin déjà envisagée
  dans `prompt-claude-design-infrastructures-scolaires.md`.
- **Export PDF** : rapport de synthèse imprimable, même famille visuelle que le rapport mensuel de
  présence déjà existant (`MonthlyAttendanceReportPdfGenerator`), réutilisable comme gabarit.

### Points d'attention

- Ce module dépend entièrement des trois précédents : son découpage fin doit attendre qu'ils soient
  au moins partiellement implémentés (en particulier, il faut une notion de **région** structurée —
  aujourd'hui absente de SIGEP — pour agréger par région plutôt que par simple texte libre).
- Recommandation : traiter ce module en dernier, après module 2 (en cours) puis 1 et 3.

---

## Module 2 — Détail et implémentation

### 1. Identification des besoins

Le DPE/DCE (direction préfectorale/régionale de l'éducation) reçoit du matériel scolaire (tables-bancs,
manuels, kits) depuis l'entrepôt central du SNIESM. Aujourd'hui, rien ne prouve formellement
qu'une livraison annoncée est bien arrivée complète à destination — ce qui ouvre la porte à des
pertes ou détournements en cours d'acheminement, sans moyen de les détecter ni de les localiser
dans la chaîne.

Besoins concrets exprimés :
- Savoir à tout moment ce qu'il y a en stock à l'entrepôt central (entrées/sorties tracées).
- Produire un bon de livraison numérique pour chaque envoi vers une école/DPE/DCE.
- Faire confirmer la réception par le directeur de l'école destinataire, via un code QR, avec
  signature — pour avoir une preuve opposable de ce qui a été effectivement reçu.
- Détecter un écart (quantité reçue ≠ quantité expédiée) dès la confirmation, pas des semaines après.

**Contrainte structurante** : le directeur d'école qui réceptionne n'a pas de compte utilisateur
SIGEP (ce ne sont pas des agents SNIESM). La confirmation de réception doit donc être une action
**publique, sans connexion**, sécurisée par un jeton unique et imprévisible porté par le QR code du
bon de livraison — même principe que la page publique de vérification de badge déjà en place dans
SIGEP (`PublicOrganizationController` et consorts), pas un nouveau mécanisme d'authentification.

### 2. Découpage des fonctionnalités

1. **Référentiel des articles** — catalogue des équipements suivis (tables-bancs, manuels, kits,
   autre), avec une unité de mesure.
2. **Entrepôt** — pour l'instant un entrepôt central par tenant (entité prévue dès maintenant pour
   ne pas bloquer une extension multi-entrepôts plus tard, sans complexifier la V1).
3. **Mouvements de stock** — réceptions fournisseur (ENTREE) et expéditions vers une destination
   (SORTIE), avec le niveau de stock courant calculé à partir de l'historique des mouvements.
4. **Bons de livraison** — une SORTIE destinée à une école donnée génère un bon de livraison
   (plusieurs lignes d'articles/quantités), avec un jeton de confirmation unique et son QR code.
5. **Confirmation de réception (publique)** — page accessible via le QR, sans connexion : affiche le
   contenu attendu, permet de saisir la quantité réellement reçue par ligne, de signer
   électroniquement (réutilise le composant `SignaturePad` déjà construit pour les PV), et de
   signaler un écart le cas échéant.
6. **Suivi des écarts** — toute ligne où quantité reçue ≠ quantité expédiée est visible dans un
   tableau dédié pour le DG (signal d'alerte détournement/perte).
7. **Documents** — PDF du bon de livraison (pour impression/accompagnement physique de la
   marchandise) avec le QR intégré.

### 3. Modèle de données

```
StockItem            (référentiel articles)
  id, tenantId, name, category [TABLE_BANC|MANUEL|KIT|AUTRE], unit, active, createdAt

Warehouse             (entrepôt)
  id, tenantId, name, location, createdAt

StockMovement         (mouvement d'entrée fournisseur — pas lié à une livraison)
  id, tenantId, warehouseId, itemId, quantity, movementDate, reference, note, createdAt

Delivery              (bon de livraison = une SORTIE vers une destination)
  id, tenantId, warehouseId, destinationName, destinationContact, destinationPhone,
  status [EN_TRANSIT|CONFIRMEE|ECART_SIGNALE], confirmationToken (unique),
  signatureReceptionnaire, recipientName, discrepancyNote, createdAt, confirmedAt

DeliveryLine
  id, deliveryId, itemId, quantityShipped, quantityReceived (null tant que non confirmé)
```

Le niveau de stock courant d'un article = somme des `StockMovement.quantity` (entrées) moins la
somme des `DeliveryLine.quantityShipped` des livraisons non annulées — calculé à la demande, pas
stocké (comme `AttendanceService` calcule le statut du jour à la volée plutôt que de le persister).

### 4. Rôles

- ADMIN (DG ou magasinier, pas de nouveau rôle technique nécessaire en V1 — réutilise ADMIN/AGENT
  existants) : enregistre les réceptions fournisseur, crée les bons de livraison.
- Directeur d'école destinataire : confirme la réception via la page publique du QR — aucun compte
  nécessaire.

### 5. Étapes d'implémentation (démarrage ci-dessous)

1. **Domaine + persistance** : entités `StockItem`, `Warehouse`, `StockMovement`, `Delivery`,
   `DeliveryLine`, migration SQL. *(démarré dans ce tour)*
2. **Référentiel + mouvements d'entrée** : CRUD articles, enregistrement des réceptions, calcul du
   stock courant par article.
3. **Bons de livraison** : création (choix articles/quantités/destination), génération du jeton +
   QR, PDF du bon.
4. **Confirmation publique** : endpoint + page sans connexion (saisie quantités reçues + signature +
   écart), passage du statut à CONFIRMEE/ECART_SIGNALE.
5. **Frontend de gestion** : pages Articles, Mouvements, Bons de livraison (liste + création +
   suivi des écarts).
