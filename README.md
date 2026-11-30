# MDD — Monde de Dév

Réseau social pour développeurs : on s'abonne à des thèmes de programmation, on lit un fil d'actualité des articles de ces thèmes, on publie des articles et on les commente.

Projet 5 du parcours *Développeur Full-Stack Java et Angular* d'OpenClassrooms, réalisé pour le client fictif **ORION** (version MVP, sans back-office).

**Stack** : Angular 22 · Spring Boot 4.2 (Java 21) · MySQL 8.4 · JWT · Docker Compose

## Fonctionnalités

| Domaine | Ce que l'utilisateur peut faire |
|---------|--------------------------------|
| Compte | S'inscrire (e-mail, nom d'utilisateur, mot de passe), se connecter avec l'e-mail **ou** le nom d'utilisateur, rester connecté entre deux visites, se déconnecter |
| Profil | Consulter et modifier e-mail, nom d'utilisateur et mot de passe ; voir ses abonnements et s'en désabonner |
| Thèmes | Voir tous les thèmes ; s'abonner (le bouton passe à « Déjà abonné », inactif) |
| Fil | Lire les articles des thèmes suivis, du plus récent au plus ancien ou l'inverse |
| Articles | Créer un article (thème, titre, contenu) ; consulter un article et ses commentaires ; commenter |

Règle de mot de passe (front et back) : 8 caractères minimum, avec au moins un chiffre, une minuscule, une majuscule et un caractère spécial. Toutes les pages sont responsive (mobile et ordinateur).

## Architecture

```text
Navigateur ── Angular SPA (:4200) ──/api──▶ API REST Spring Boot (:8080) ──JPA──▶ MySQL (Docker :3306)
                    │  proxy /api en dev            │ controller → service → repository
                    │  Bearer JWT (intercepteur)    │ Spring Security stateless + BCrypt
```

- **Back** (`back/`) : architecture en couches. Les contrôleurs exposent le contrat HTTP, les services portent les règles métier et les transactions, les repositories Spring Data gèrent la persistance. Les entités ne sortent jamais de l'API : réponses en DTO. Toutes les erreurs passent par un `GlobalExceptionHandler` unique qui renvoie un JSON homogène (`status`, `code`, `message`, `path`, `errors`).
- **Front** (`front/`) : un dossier par fonctionnalité (`auth`, `feed`, `topics`, `posts`, `profile`, `layout`). Composants standalone en `OnPush`, état en signals, formulaires réactifs, routes chargées à la demande, `authGuard` et `authInterceptor`.
- **Sécurité** : JWT HS256 sans session serveur. Seuls l'inscription, la connexion et la liste des thèmes sont publiques ; le reste de `/api/**` exige `Authorization: Bearer <jwt>`. Les 401/403 sont renvoyés en JSON.

Détails et justification des choix : [`docs/Justificatif_choix_techniques.pdf`](docs/Justificatif_choix_techniques.pdf).

## Prérequis

- Docker Desktop (Docker Compose)
- Java **21** ou plus récent (le Maven Wrapper est fourni, pas besoin d'installer Maven)
- Node.js **≥ 24.15** (voir `front/.nvmrc`) et npm

## Démarrage

```bash
# 1. Variables d'environnement (optionnel : les valeurs par défaut marchent en local)
cp .env.example .env

# 2. Base de données (à lancer avant le back)
docker compose up -d

# 3. API — http://localhost:8080
cd back
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run

# 4. Front — http://localhost:4200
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

Au premier démarrage sur une base vide, l'API crée 4 utilisateurs, 6 thèmes (Java, Angular, DevOps, Sécurité, Base de données, Soft skills), 10 articles et 10 commentaires. Chaque utilisateur a des abonnements différents, donc un fil différent.

| Utilisateur | Mot de passe |
|-------------|--------------|
| `alice`, `bob`, `charlie`, `diana` | `Password1!` |

Pour repartir d'une base vide et rejouer le jeu de données :

```bash
docker compose down -v
docker compose up -d
# puis relancer le back
```

### Configuration

| Variable | Rôle | Valeur par défaut (dev) |
|----------|------|-------------------------|
| `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD` | Base Docker | `mdd` / `mdd` / `mdd_secret` / `root_secret` |
| `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Connexion de l'API | MySQL local |
| `MDD_JWT_SECRET` | Clé de signature JWT (≥ 32 octets) | valeur de dev, **à changer hors local** |
| `MDD_JWT_EXPIRATION_MS` | Durée de vie du jeton | 86 400 000 (24 h) |

`.env` n'est jamais commité ; `.env.example` sert de modèle.

## API

| Méthode | Route | Accès | Rôle |
|---------|-------|-------|------|
| POST | `/api/auth/register` | public | Inscription → 201 + JWT |
| POST | `/api/auth/login` | public | Connexion (e-mail ou nom d'utilisateur) → JWT |
| GET / PUT | `/api/auth/me` | connecté | Profil avec abonnements / mise à jour (JWT renouvelé) |
| GET | `/api/topics` | public | Liste des thèmes |
| POST / DELETE | `/api/topics/{id}/subscribe` | connecté | S'abonner (201) / se désabonner (204) |
| GET | `/api/posts/feed?sort=desc\|asc` | connecté | Fil d'actualité |
| GET / POST | `/api/posts` | connecté | Tous les articles / créer un article |
| GET | `/api/posts/{id}` | connecté | Détail d'un article |
| GET / POST | `/api/posts/{id}/comments` | connecté | Commentaires d'un article / commenter |

Une collection Postman prête à l'emploi est fournie : [`postman/`](postman/README.md) (la requête « Login » enregistre le JWT automatiquement).

## Tests

```bash
cd back && ./mvnw verify                  # JUnit 5 : tranches MockMvc, Data JPA (H2), filtre JWT, contexte
cd front && npx ng test --watch=false     # Vitest : services HTTP, composants
cd front && npx ng build                  # build de production
```

Les tests back n'ont pas besoin de Docker : ils utilisent une base H2 en mode MySQL.

## Structure du dépôt

```text
back/       API Spring Boot (Maven Wrapper)
front/      Application Angular
docs/       Spécifications ORION et justificatif des choix techniques
postman/    Collection et environnement Postman
docker-compose.yml   MySQL 8.4 + phpMyAdmin
```

## Workflow Git

Une branche par étape du projet (`feature/N-description`), fusionnée dans `main` par pull request. Messages de commit au format [Conventional Commits](https://www.conventionalcommits.org/fr/) (`feat(scope): …`, `fix(ui): …`, `docs: …`).
