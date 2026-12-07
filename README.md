# MDD : Monde de Dév

Réseau social pour développeurs : on s'abonne à des thèmes de programmation, on lit un fil d'actualité des articles de ces thèmes, on publie des articles et on les commente.

Projet 5 du parcours *Développeur Full-Stack Java et Angular* d'OpenClassrooms, réalisé pour le client fictif **ORION** (version MVP, sans back-office).

**Stack** : Angular 22 · Spring Boot 4.2 (Java 21) · MySQL 8.4 · JWT · Docker Compose

![CI](https://github.com/WN59/PROJET5_OCR/actions/workflows/ci.yml/badge.svg)

Version **1.1.1** : voir le [CHANGELOG](CHANGELOG.md).

## Fonctionnalités

| Domaine | Ce que l'utilisateur peut faire |
|---------|--------------------------------|
| Compte | S'inscrire (e-mail, nom d'utilisateur, mot de passe), se connecter avec l'e-mail **ou** le nom d'utilisateur, rester connecté entre deux visites, se déconnecter |
| Profil | Consulter et modifier e-mail, nom d'utilisateur et mot de passe ; voir ses abonnements et s'en désabonner |
| Thèmes | Voir tous les thèmes ; s'abonner (le bouton passe à « Déjà abonné », inactif) |
| Fil | Lire les articles des thèmes suivis, du plus récent au plus ancien ou l'inverse |
| Articles | Créer un article (thème, titre, contenu) ; consulter un article et ses commentaires ; commenter |

Règle de mot de passe (front et back) : de 8 à 72 caractères sans accent ni espace (72 : limite de BCrypt), avec au moins un chiffre, une minuscule, une majuscule et un caractère spécial. Toutes les pages sont responsive (mobile et ordinateur).

## Architecture

```text
Navigateur ── Angular SPA (:4200) ──/api──▶ API REST Spring Boot (:8080) ──JPA──▶ MySQL (Docker :3306)
                    │  proxy /api en dev            │ controller → service → repository
                    │  Bearer JWT (intercepteur)    │ Spring Security stateless + BCrypt
```

- **Back** (`back/`) : architecture en couches. Les contrôleurs exposent le contrat HTTP, les services portent les règles métier et les transactions, les repositories Spring Data gèrent la persistance. Les entités ne sortent jamais de l'API : réponses en DTO. Toutes les erreurs passent par un `GlobalExceptionHandler` unique qui renvoie un JSON homogène (`status`, `code`, `message`, `path`, `errors`).
- **Front** (`front/`) : un dossier par fonctionnalité (`auth`, `feed`, `topics`, `posts`, `profile`, `layout`). Composants standalone en `OnPush`, état en signals, formulaires réactifs, routes chargées à la demande, `authGuard` et `authInterceptor`.
- **Sécurité** : JWT HS256 sans session serveur. Seuls l'inscription, la connexion et la liste des thèmes sont publiques ; le reste de `/api/**` exige `Authorization: Bearer <jwt>`. Les 401 sont renvoyés en JSON.

Détails et justification des choix : [`docs/Justificatif_choix_techniques.pdf`](docs/Justificatif_choix_techniques.pdf).

## Prérequis

- Docker Desktop (Docker Compose)
- Java **21** ou plus récent (le Maven Wrapper est fourni, pas besoin d'installer Maven)
- Node.js **≥ 24.15** (voir `front/.nvmrc`) et npm

## Démarrage

```bash
# 1. Variables de Docker Compose (optionnel : les valeurs par défaut marchent en local)
cp .env.example .env

# 2. Base de données (à lancer avant le back)
docker compose up -d

# 3. API : http://localhost:8080
cd back
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run

# 4. Front : http://localhost:4200
cd front
npm install
npm start                     # proxy /api → http://localhost:8080
```

| Service | URL |
|---------|-----|
| Application | http://localhost:4200 |
| API | http://localhost:8080/api |
| phpMyAdmin | http://localhost:8081 |

### Données de démonstration

La base est créée par deux scripts SQL du dossier `database/`, que l'image MySQL exécute d'elle-même au premier `docker compose up` (volume vide) :

- `01-schema.sql` crée les tables. L'API ne les modifie jamais : au démarrage, Hibernate vérifie seulement qu'elles correspondent aux entités (`ddl-auto=validate`) et refuse de démarrer sinon.
- `02-data.sql` insère 4 utilisateurs, 6 thèmes (Java, Angular, DevOps, Sécurité, Base de données, Soft skills), 10 articles et 10 commentaires. Chaque utilisateur a des abonnements différents, donc un fil différent. Les tests du back rejouent ce même fichier sur H2.

| Utilisateur | Mot de passe |
|-------------|--------------|
| `alice`, `bob`, `charlie`, `diana` | `Password1!` |

Pour repartir d'une base vide et rejouer les scripts (efface toutes les données locales) :

```bash
docker compose down -v
docker compose up -d
```

### Configuration

| Variable | Rôle | Valeur par défaut (dev) |
|----------|------|-------------------------|
| `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` | Base Docker | `mdd` / `mdd` / `mdd_secret` / `root_secret` |
| `MYSQL_PORT`, `PHPMYADMIN_PORT` | Ports exposés par Docker | `3306` / `8081` |
| `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Connexion de l'API | MySQL local |
| `MDD_JWT_SECRET` | Clé de signature JWT (≥ 32 octets) | valeur de dev, **à changer hors local** |
| `MDD_JWT_EXPIRATION_MS` | Durée de vie du jeton | 86 400 000 (24 h) |

`.env` n'est jamais commité ; `.env.example` sert de modèle.

Le fichier `.env` est lu par **Docker Compose** uniquement (MySQL et phpMyAdmin). L'API lancée avec `./mvnw spring-boot:run` ne le lit pas : elle prend les variables d'environnement du terminal, sinon ses valeurs par défaut, identiques à celles de Docker. Si vous changez `MYSQL_USER` ou `MYSQL_PASSWORD` dans `.env`, définissez aussi `SPRING_DATASOURCE_USERNAME` et `SPRING_DATASOURCE_PASSWORD` dans le terminal avant de lancer l'API.

## API

Base : `http://localhost:8080/api`. Corps et réponses en JSON. Routes marquées « connecté » : en-tête `Authorization: Bearer <jwt>` obligatoire, sinon **401**.

### Authentification et profil (`/api/auth`)

| Méthode | Route | Accès | Corps de la requête | Réponse | Erreurs |
|---------|-------|-------|---------------------|---------|---------|
| POST | `/auth/register` | public | `{ email, username, password }` | **201** `AuthResponse` | 400 validation ; 409 e-mail ou nom déjà utilisé |
| POST | `/auth/login` | public | `{ login, password }` (`login` = e-mail **ou** nom d'utilisateur) | **200** `AuthResponse` | 400 ; 401 « Identifiants invalides. » |
| GET | `/auth/me` | connecté | - | **200** `UserProfile` | 401 |
| PUT | `/auth/me` | connecté | `{ email, username, password }` (`password` vide = inchangé) | **200** `AuthResponse` (nouveau jeton) | 400 ; 401 ; 409 |

- `AuthResponse` : `{ token, type: "Bearer", user: UserProfile }`
- `UserProfile` : `{ id, email, username, subscriptions: Topic[] }` (jamais de mot de passe)
- Validation : e-mail valide ; nom d'utilisateur de 3 à 100 caractères ; mot de passe conforme à la règle ci-dessus.

### Thèmes et abonnements (`/api/topics`)

| Méthode | Route | Accès | Corps | Réponse | Erreurs |
|---------|-------|-------|-------|---------|---------|
| GET | `/topics` | public | - | **200** `Topic[]` | - |
| POST | `/topics/{topicId}/subscribe` | connecté | - | **201** `Topic` | 404 thème inconnu ; 409 déjà abonné |
| DELETE | `/topics/{topicId}/subscribe` | connecté | - | **204** | 404 thème inconnu ou pas abonné |

- `Topic` : `{ id, name, description }`

### Articles et fil d'actualité (`/api/posts`)

| Méthode | Route | Accès | Corps | Réponse | Erreurs |
|---------|-------|-------|-------|---------|---------|
| GET | `/posts/feed?sort=desc` | connecté | - | **200** `Post[]` des thèmes suivis ; `sort=desc` (défaut, plus récent d'abord) ou `asc` | 401 |
| GET | `/posts` | connecté | - | **200** tous les `Post[]`, plus récent d'abord | 401 |
| GET | `/posts/{id}` | connecté | - | **200** `Post` | 404 |
| POST | `/posts` | connecté | `{ topicId, title, content }` (titre ≤ 200 caractères) | **201** `Post` | 400 ; 404 thème inconnu |

- `Post` : `{ id, title, content, topicId, topicName, authorId, authorUsername, createdAt }` ; auteur et date sont fixés par le serveur.

### Commentaires (`/api/posts/{postId}/comments`)

| Méthode | Route | Accès | Corps | Réponse | Erreurs |
|---------|-------|-------|-------|---------|---------|
| GET | `/posts/{postId}/comments` | connecté | - | **200** `Comment[]`, du plus ancien au plus récent | 404 article inconnu |
| POST | `/posts/{postId}/comments` | connecté | `{ content }` | **201** `Comment` | 400 ; 404 article inconnu |

- `Comment` : `{ id, content, postId, authorId, authorUsername, createdAt }` ; pas de réponse à un commentaire (non récursif).

### Format des erreurs

Toutes les erreurs ont la même forme, produite par un gestionnaire unique (`GlobalExceptionHandler`) ; les messages sont en français et ne contiennent aucun détail technique.

```json
{
  "timestamp": "2026-12-01T09:30:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "La requête contient des données invalides.",
  "path": "/api/auth/register",
  "errors": [{ "field": "password", "message": "Le mot de passe doit contenir de 8 à 72 caractères sans accent ni espace, dont une majuscule, une minuscule, un chiffre et un caractère spécial." }]
}
```

Codes : `VALIDATION_ERROR` et `BAD_REQUEST` (400), `UNAUTHORIZED` (401), `NOT_FOUND` (404), `METHOD_NOT_ALLOWED` (405), `CONFLICT` (409), `UNSUPPORTED_MEDIA_TYPE` (415), `INTERNAL_ERROR` (500), `DB_ERROR` (503).

Une collection Postman prête à l'emploi est fournie : [`postman/`](postman/README.md) (la requête « Login » enregistre le JWT automatiquement).

## Tests

| Niveau | Outils | Commande | Résultat |
|--------|--------|----------|----------|
| Back : unitaires, tranches web et JPA, intégration sécurité | JUnit 5, Mockito, MockMvc, H2 | `cd back && ./mvnw verify` | 82 tests, couverture 97 % des lignes |
| Front : unitaires (services, composants, guard, intercepteur) | Jest + jest-preset-angular | `cd front && npm test` | 65 tests |
| Front : couverture | Jest | `cd front && npm run test:coverage` | 94 % des lignes |
| Parcours de bout en bout | Cypress | `cd front && npm run e2e` | 6 scénarios |

- **Couverture** : un seuil de **70 %** est imposé côté back (JaCoCo, `./mvnw verify` échoue en dessous) et côté front (Jest, `npm run test:coverage` échoue en dessous).
- **Rapports** (générés à chaque exécution, non versionnés ; ouvrir le fichier `index.html` dans un navigateur) :

  | Rapport | Emplacement |
  |---------|-------------|
  | Couverture back (JaCoCo) | `back/target/site/jacoco/index.html` |
  | Résultats des tests back (Surefire) | `back/target/surefire-reports/` |
  | Couverture front (Jest) | `front/coverage/index.html` |
  | Tests de bout en bout (Cypress, mochawesome) | `front/cypress/reports/html/index.html` |
- **Back** : les tests n'ont pas besoin de Docker, ils utilisent une base H2 en mode MySQL.
- **E2E** : l'application doit tourner (MySQL Docker, API sur `:8080`, front sur `:4200`) et Google Chrome doit être installé (`npm run e2e` lance Chrome en mode headless). Chaque scénario crée son propre utilisateur, les comptes de démonstration ne sont pas modifiés. `npm run e2e:open` ouvre l'interface interactive de Cypress.
- **Captures d'écran** de l'interface (annexes du justificatif) : `cd front && npm run captures` (application démarrée, Chrome installé) ; images dans `front/cypress/screenshots/`.
- **CI** : GitHub Actions (`.github/workflows/ci.yml`) lance le build et les tests back et front à chaque push sur `main` et à chaque pull request, et publie les rapports de couverture.

## Documentation du code

Les classes du back sont commentées en Javadoc (en français). Pour générer la documentation HTML :

```bash
cd back && ./mvnw javadoc:javadoc
```

Puis ouvrir `back/target/reports/apidocs/index.html` dans un navigateur. La commande échoue si un commentaire est mal formé.

## Structure du dépôt

```text
back/       API Spring Boot (Maven Wrapper)
front/      Application Angular (tests Jest dans src/, e2e Cypress dans cypress/)
docs/       Spécifications ORION et justificatif des choix techniques (avec annexes)
.github/    Intégration continue GitHub Actions
postman/    Collection et environnement Postman
database/   Scripts SQL de la base : schéma (01) puis données de démonstration (02)
docker-compose.yml   MySQL 8.4 + phpMyAdmin
CHANGELOG.md         Historique des versions
```

## Workflow Git

Une branche par étape du projet (`feature/N-description`), fusionnée dans `main` par pull request. Chaque version livrée a sa branche `release/x.y.z` et son tag `vx.y.z`. Messages de commit au format [Conventional Commits](https://www.conventionalcommits.org/fr/) (`feat(scope): …`, `fix(ui): …`, `docs: …`).
