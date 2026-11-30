# CLAUDE.md — MDD (Monde de Dév), projet 5 OpenClassrooms

Projet de formation OpenClassrooms (P5) : réseau social de développeurs pour le client fictif **ORION**.
Monorepo `back/` (Spring Boot) + `front/` (Angular) + MySQL dans Docker.

## Priorité des règles

1. **Contraintes ORION / OpenClassrooms** (`docs/Contraintes+techniques.pdf`, `docs/Spécifications+fonctionnelles.pdf`) : non négociables.
2. **Conventions déjà en place dans ce projet** (ce fichier) : elles priment sur le `~/.claude/CLAUDE.md` global.
3. Le CLAUDE.md global ne s'applique que là où ce fichier ne dit rien. Tout écart (Java 25, Flyway, records, ProblemDetail, Testcontainers, CI…) se **propose**, ne s'applique pas sans accord.

### Contraintes ORION (imposées)

- Front et back séparés, communication par API ; l'échange doit être sécurisé (méthode libre → JWT ici).
- Principes **SOLID** (un argument d'évaluation : garder une responsabilité par classe).
- Back : Java / Spring (IoC/DI), Spring Boot recommandé, **modules Spring en priorité** (Spring Data, Spring Security…).
- Front : TypeScript / Angular, Angular CLI, bonnes pratiques de sécurité Angular.
- Git + GitHub, **un seul dépôt**.
- MVP sans back-office.

### Exigences fonctionnelles à ne pas casser

- Connexion par **e-mail ou nom d'utilisateur** ; la session **persiste** entre les visites (JWT en `localStorage`).
- Mot de passe : ≥ 8 caractères, au moins un chiffre, une minuscule, une majuscule et un caractère spécial. Règle dupliquée volontairement : `RegisterRequest.PASSWORD_REGEX` (back, réutilisé par `UpdateProfileRequest`) et `front/src/app/auth/password.ts`.
- Page Thèmes : après « S'abonner », le bouton devient **inactif** et affiche « Déjà abonné ». Le **désabonnement se fait uniquement depuis le profil**.
- Fil d'actualité : articles des thèmes suivis, tri du plus récent au plus ancien par défaut, inversable.
- Article et commentaire : auteur et date définis automatiquement côté serveur ; commentaires non récursifs.
- Toutes les pages **responsive** (mobile + desktop), conformes aux maquettes Figma.

## Stack (versions en place — ne pas monter sans accord)

| Couche | Version |
|--------|---------|
| Back | Spring Boot **4.2.0**, Java **21** (`pom.xml`), Jakarta EE 11, Hibernate 7, Jackson 3 (`tools.jackson`), jjwt 0.12.6, Lombok |
| Base | MySQL **8.4** (Docker) ; H2 en mode MySQL pour les tests |
| Front | Angular **22.3**, TypeScript ~6.0, Angular Material 3, Vitest 5 (builder `@angular/build:unit-test`) |
| Outils | Node ≥ 24.15 (`front/.nvmrc`), npm 11, Maven Wrapper |

Dev sous Windows (Java 25 installé : compile en cible 21 sans problème).

## Commandes

```bash
docker compose up -d                 # MySQL :3306 + phpMyAdmin :8081 (avant le back)
cd back && ./mvnw spring-boot:run    # API :8080 (Windows : mvnw.cmd)
cd back && ./mvnw verify             # build + tests back (H2, pas besoin de Docker)
cd front && npm install && npm start # :4200, proxy /api -> :8080 (proxy.conf.json)
cd front && npx ng build
cd front && npx ng test --watch=false
docker compose down -v               # repart d'une base vide -> le seed se rejoue
```

Comptes seed (`DataInitializer`, base vide uniquement) : `alice`, `bob`, `charlie`, `diana` / `Password1!`.
Variables d'environnement : `.env.example` (versionné) → `.env` (ignoré). Secret JWT : `MDD_JWT_SECRET` (≥ 32 octets).

## Architecture

### Back (`back/src/main/java/com/openclassrooms/mddapi/`) — par couche

`controller` → `service` → `repository`, plus `dto`, `entity`, `exception`, `security`, `config`.

- Contrôleurs fins : pas de logique métier, `@Valid` sur les corps, codes HTTP explicites (201 création, 204 suppression).
- Services : règles métier, `@Transactional` (`readOnly = true` en lecture), mapping entité → DTO via `XxxDto.fromEntity(...)`. Jamais d'entité JPA renvoyée par l'API.
- Repositories Spring Data ; `JOIN FETCH` / `@EntityGraph` pour éviter le N+1 ; `spring.jpa.open-in-view=false`.
- Erreurs : exceptions métier (`ResourceNotFoundException`, `ConflictException`, `UnauthorizedException`) traduites par **un seul** `GlobalExceptionHandler` en `ErrorResponse` JSON (`status`, `code`, `message`, `path`, `errors[]`). Messages en français, aucun détail technique exposé (messages génériques pour 400 techniques / 500).
- Sécurité : JWT HS256 stateless (`JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`), BCrypt, CORS via `app.cors.allowed-origins`. Publics : `POST /api/auth/register|login`, `GET /api/topics`. Le reste de `/api/**` exige `Authorization: Bearer`. 401/403 renvoyés en JSON (`JsonAuthEntryPoint`, `JsonAccessDeniedHandler`). Le filtre JWT est désactivé comme filtre servlet (`FilterRegistrationBean`) pour ne tourner que dans la chaîne Security.
- Config : `application.properties` + `@ConfigurationProperties` (`JwtProperties`, préfixe `app.jwt`).
- Schéma : `ddl-auto=update` (pas de Flyway). Créer une migration ou changer cette stratégie = demander d'abord.

Endpoints : `/api/auth` (register, login, `GET|PUT /me`), `/api/topics` (+ `POST|DELETE /{id}/subscribe`), `/api/posts` (liste, `/feed?sort=asc|desc`, `/{id}`, création), `/api/posts/{postId}/comments`. Collection Postman : `postman/`.

### Front (`front/src/app/`) — par fonctionnalité

`auth/` (service, guard, intercepteur, login, register, modèles, `password.ts`), `feed/`, `home/`, `layout/header/`, `posts/` (liste, création, détail, services post/commentaire), `profile/`, `topics/`, `shared/` (`api-error.ts`).

- Nommage du guide de style Angular récent : `login.ts` / classe `Login`, `auth-service.ts` / `AuthService` (pas de suffixe `.component`).
- Composants standalone, `ChangeDetectionStrategy.OnPush`, `inject()`, signals pour l'état, `@if`/`@for`, membres utilisés par le template en `protected`.
- Formulaires réactifs (`FormBuilder.nonNullable`) ; abonnements HTTP avec `takeUntilDestroyed`.
- Routes en `loadComponent` (lazy), `authGuard` sur les pages connectées.
- `authInterceptor` ajoute le Bearer et purge la session sur 401.
- Messages d'erreur : `apiErrorMessage(err, 'repli')` (lit `ErrorResponse.message`).
- Styles : tokens Figma et utilitaires globaux dans `src/styles/` (`_tokens.scss`, `_utilities.scss` → classes `mdd-*`, `app-*`) ; assets servis depuis `front/public/`.

## Tests

Outils retenus pour l'étape 7 : **back JUnit 5 + Mockito** (+ MockMvc), **front Jest (unitaires) + Cypress (e2e)**. Le front tourne aujourd'hui sous Vitest (défaut Angular 22) : la bascule vers Jest fait partie de l'étape 7.

- Back : `@WebMvcTest` (contrôleurs, sécurité exclue, `@MockitoBean`), `@DataJpaTest` (services avec H2), test unitaire du filtre JWT, `@SpringBootTest` de chargement du contexte.
- Front : Vitest avec `globals` (pas d'import de `describe`/`it`), `HttpTestingController` pour les services, TestBed pour les composants.
- « Terminé » = `./mvnw verify` et `ng build` + `ng test --watch=false` passent.

## Conventions

- Langue : **commentaires, Javadoc, messages utilisateur et d'erreur en français** (convention du projet) ; identifiants en anglais.
- Back : indentation par tabulations ; Lombok (`@Getter/@Setter/@Builder`, jamais `@Data` sur une entité) ; DTO en classes Lombok (pas de records) ; injection par constructeur.
- Front : 2 espaces ; Prettier présent dans les devDependencies mais **pas encore appliqué** au code (pas de config) — ne pas reformater en masse sans accord.
- Fins de ligne LF (`.gitattributes`, `.vscode/settings.json`).
- Git : voir « Workflow GitHub » ci-dessous. Jamais de commit/push/PR/merge sans demande explicite.
- `local/` est hors Git : notes de travail (`suivi.md`, brouillon du justificatif, scripts de régénération de l'ODT).

## Workflow GitHub (à reproduire à chaque étape du parcours)

Dépôt `WN59/PROJET5_OCR`. Chaque étape OC N suit le même cheminement, piloté par l'IA à la demande :

1. **Issue GitHub** titrée `Feature/N-description` (labels `feature` + `enhancement`/`documentation`…, assignée à WN59), corps en français : `## Objectif`, `## Approche` (« 1 commit par livrable »), `## Plan (ordre envisage)` avec cases à cocher `N.1`, `N.2`…, `## Livrable attendu`, `## Points de vigilance`, `## Branche`, `## Refs`.
2. **Branche** `feature/N-description` créée depuis `main` à jour.
3. **Un commit par livrable** du plan, Conventional Commits en français (`feat(auth): …`, `fix(ui): …`, `docs: …`, `chore(seed): …`), puis push ; cocher la case correspondante de l'issue.
4. **PR vers `main`** : `## Summary` (puces) + `## Test plan` (cases à cocher) + `Closes #N`. Fusion par **merge commit** (pas de squash) ; **ne pas supprimer les branches** après merge.
5. Corrections hors étape : branche `fix/...` + PR dédiée.

`develop` existe mais n'est plus utilisée. Fin de projet (étape 8) : branche de release + tag.

## Attendus OpenClassrooms (projet 5, option B — scénario fictif ORION)

Page du projet : https://openclassrooms.com/fr/paths/2460/projects/4081/9487-option-b---mission---prenez-en-charge-le-developpement-d'une-application-full-stack (connexion requise).
Maquettes Figma (à respecter globalement, pas au pixel près) : https://www.figma.com/file/Rflr3TVBog35BNMnn0DF09/Maquettes-MDD-(desktop-et-mobile)?node-id=0%3A1

Fortes attentes de l'évaluation : définir l'architecture, **justifier** les choix, **superviser l'IA** (déléguer des tâches simples, relire, valider), réaliser une **revue technique**, documenter pour les collègues et les utilisateurs.

**Livrables** (zip nommé `Titre_du_projet_(Option B) nom_prénom`, déposé 48 h avant la soutenance) :
- Dépôt GitHub : architecture et code front ; architecture et code back avec données sécurisées ; code des tests + instructions pour les lancer ; code refactorisé selon les conventions ; README technique + configuration (**chaque endpoint documenté dans le README**).
- Documentation (`docs/Justificatif_choix_techniques`, modèle OC) **avec annexes** : captures d'écran de l'UI, analyse des besoins front-end, définition des données, **rapport de couverture et de tests**, rapport de revue technique (forces, axes d'amélioration, recommandations), FAQ utilisateur (cas d'usage, erreurs courantes, solutions).

**Recommandations des étapes 6 à 8** : UI/UX (hiérarchie visuelle, espacements, contrastes, navigation clavier, attributs ARIA), sécurité sans surcomplexité, tests JUnit + Jest (ici Vitest) + Cypress, **couverture ≥ 70 %**, Javadoc, principes SOLID, nettoyage du code, conventions Git (merge des branches, branche de release, tags).

**Soutenance** (30 min, l'évaluateur joue Orlando) : 15 min de présentation (contexte, besoins, choix front/back/API/BDD/tests, difficultés, résultats, perspectives ; montrer la cohérence avec specs et maquettes), 10 min de questions (choix techniques, intégration front/back, tests et qualité, supervision de l'IA, documentation et maintenance), 5 min de debrief. Présentation entre 10 et 20 min, sinon refusée.

OpenClassrooms propose aussi un « Journal de l'IA » (Notion) pour tracer chaque usage : demande, production, ce qui a été gardé, vérification.

## Documentation du projet

- `docs/Justificatif_choix_techniques.odt` / `.pdf` : **générés** par `python local/rebuild-odt-from-template.py` à partir de `local/justificatif-brouillon.md` (seule source du contenu ; modèle ODT et figures dans `local/justificatif-assets/`). Modifier le brouillon puis relancer le script (LibreOffice + PyMuPDF requis).
- `README.md` : installation, configuration, endpoints, tests.
- `postman/` : collection et environnement.

## Points ouverts

- Avancement : **étape 6** (mise en forme graphique + sécurité) en cours sur `feature/6-mise-forme-graphique`. Les tests, la couverture et la revue relèvent de l'étape 7 ; la finalisation (Javadoc, nettoyage, release, tag) de l'étape 8 : ne pas les anticiper sans demande.
- Rapport de couverture (JaCoCo côté back, couverture Vitest côté front) et tests e2e Cypress : pas encore en place.
- Captures d'écran de l'UI pour les annexes.
- Date de soutenance.
- Branche `develop` inutilisée ; branche de release et tag à créer à la fin.
