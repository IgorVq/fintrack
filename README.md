# FinTrack

Plateforme de gestion des transactions financières (Spring Boot, MySQL, JWT).

## Démarrage rapide

### Jeu de données de test

Un fichier `fintrack.sql` est fourni pour initialiser la base avec des données de test.
```bash
mysql -u <mysql_user> -p <database_name> < fintrack.sql
```

Comptes de test :

- **COMPTABLE**  
  email: `comptable@comptable.com`  
  password: `comptable`
- **MANAGER**  
  email: `manager@manager.com`  
  password: `manager`
- **ADMIN**  
  email: `admin@admin.com`  
  password: `admin`

### Build

```bash
mvn clean package
```

Déploiement Tomcat (WAR) : `target/fintrack.war`

### Configuration locale

Le fichier `application.properties` est **ignoré** par Git.

Pour démarrer rapidement :
1. Copie `src/main/resources/application.properties.example` vers  
   `src/main/resources/application.properties`
2. Renseigne les variables suivantes :
   - `DB_USER`
   - `DB_PASSWORD`
   - `JWT_SECRET`

Tu peux aussi passer les variables via l’environnement :
```
DB_USER=root
DB_PASSWORD=secret
JWT_SECRET=change_me
```

## Documentation technique

### Authentification

- Auth via JWT.
- Endpoint public :
  - `POST /api/auth/login`
- Les autres endpoints sont protégés par rôles.

### Swagger / OpenAPI

- UI : `http://localhost:8080/fintrack/swagger-ui.html`
- JSON : `http://localhost:8080/fintrack/v3/api-docs`
- Collection Postman : `fintrack.postman_collection.json`

## Documentation fonctionnelle

### Rôles

- **ADMIN** : gestion complète des utilisateurs, finalisation des transactions, accès aux audits et rapports.
- **MANAGER** : validation des transactions, accès aux rapports et validations.
- **COMPTABLE** : création/modification de transactions (uniquement les siennes).

### Cas d’usage principaux

1. **Authentification**
   - L’utilisateur s’authentifie via `/api/auth/login`.
   - Il reçoit un JWT à envoyer dans `Authorization: Bearer <token>`.

2. **Gestion des utilisateurs (ADMIN)**
   - Création/modification/suppression d’utilisateurs.
   - Désactivation/activation (soft delete logique).

3. **Gestion des transactions**
   - Le **COMPTABLE** crée une transaction.
   - Le **COMPTABLE** peut modifier *uniquement ses transactions* tant qu’elles sont `EN_ATTENTE`.
   - Le **MANAGER** valide une transaction `EN_ATTENTE`.
   - Le **ADMIN** finalise une transaction `VALIDEE`.

4. **Reporting (MANAGER/ADMIN)**
   - Génération d’un report sur une période donnée via `start` et `end`.

5. **Audit**
   - Lecture des logs d’audit (ADMIN).
   - Les logs sont créés automatiquement lors des actions métier clés.

### Workflows métier

#### Workflow Transaction

1. **Création** (`COMPTABLE`)
   - Statut initial : `EN_ATTENTE`.
   - Audit : `TRANSACTION_CREATED`.

2. **Modification** (`COMPTABLE`, **uniquement si** `EN_ATTENTE` et transaction du comptable)
   - Audit : `TRANSACTION_UPDATED`.

3. **Validation** (`MANAGER`, **uniquement si** `EN_ATTENTE`)
   - Statut : `VALIDEE`.
   - Audit : `TRANSACTION_VALIDATED`.
   - Enregistrement dans `transaction_validations`.

4. **Finalisation** (`ADMIN`, **uniquement si** `VALIDEE`)
   - Statut : `FINALISEE`.
   - Audit : `TRANSACTION_FINALIZED`.
   - Enregistrement dans `transaction_validations`.

#### Workflow User

1. **Création** (`ADMIN`)
   - Audit : `USER_CREATED`.
2. **Désactivation** (`ADMIN`)
   - Audit : `USER_DISABLED`.

#### Workflow Auth

- `LOGIN_SUCCESS` ou `LOGIN_FAILED` enregistré à chaque tentative de login.

## Endpoints (rôles)

### Public
- `GET /`
- `POST /api/auth/login`

### Users (ADMIN)
- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `PATCH /api/users/{id}/disable`
- `PATCH /api/users/{id}/enable`

### Transactions
- `GET /api/transactions` (COMPTABLE, MANAGER, ADMIN)
  - filtres : `type`, `category`, `start`, `end`
- `GET /api/transactions/{id}` (COMPTABLE, MANAGER, ADMIN)
- `POST /api/transactions` (COMPTABLE)
- `PUT /api/transactions/{id}` (COMPTABLE, **statut EN_ATTENTE + propriétaire**)
- `DELETE /api/transactions/{id}` (ADMIN)
- `POST /api/transactions/{id}/validate` (MANAGER, **statut EN_ATTENTE**)
- `POST /api/transactions/{id}/finalize` (ADMIN, **statut VALIDEE**)

### Reports (MANAGER, ADMIN)
- `GET /api/reports?start=YYYY-MM-DD&end=YYYY-MM-DD`

### Audit logs (ADMIN)
- `GET /api/audit-logs`
- `GET /api/audit-logs/{id}`

### Transaction validations (MANAGER, ADMIN)
- `GET /api/transaction-validations`
- `GET /api/transaction-validations/{id}`

## Codes de retour attendus

- **200 OK** : succès standard (GET, action métier).
- **201 Created** : création de ressource (POST /users, /transactions).
- **204 No Content** : succès sans contenu (DELETE, PATCH disable/enable, finalize).
- **400 Bad Request** : paramètres invalides.
- **401 Unauthorized** : token absent ou invalide (géré par Spring Security).
- **403 Forbidden** : rôle insuffisant (géré par Spring Security).
- **404 Not Found** : ressource inexistante.
- **409 Conflict** : conflit de workflow (ex : statut incorrect).

## Plan de tests

### 1) Tests unitaires

Objectif : tester la logique métier sans dépendances externes.

Exemples :
- `TransactionService` :
  - update refusé si statut ≠ `EN_ATTENTE`
  - validation refusée si statut ≠ `EN_ATTENTE`
  - finalisation refusée si statut ≠ `VALIDEE`
- `ReportService` :
  - erreur si `start > end`
  - calculs de crédits/débits/balance

### 2) Tests d’intégration

Objectif : tester l’API + DB.

Exemples :
- CRUD utilisateurs (ADMIN).
- Workflow transaction complet (création → validation → finalisation).
- Report sur période.
- Audit log auto (vérifier les actions).
