# Changelog

Toutes les évolutions notables du projet MDD. Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions selon [SemVer](https://semver.org/lang/fr/).

## [Non publié]

### Documentation
- README : le fichier `.env` n'est lu que par Docker Compose.
- Justificatif 1.9.1 : la page listant tous les articles (`/posts`) est décrite comme accessible par son adresse uniquement, et la FAQ renvoie vers la page « Thèmes » pour découvrir de nouveaux thèmes.
- Justificatif 1.9.2 : ponctuation allégée (points-virgules remplacés par des virgules ou des points), sans changement de contenu.

## [1.1.1] - 2026-12-07

### Modifications
- L'utilisateur connecté est fourni aux contrôleurs par `@AuthenticationPrincipal`, le mécanisme standard de Spring Security ; les services reçoivent seulement son identifiant et ne dépendent plus de Spring Security. `CurrentUserService` est supprimé. Aucun changement pour l'API.
- Abonnement, désabonnement, fil d'actualité, création d'article et de commentaire : l'utilisateur est désigné par une référence JPA (`getReferenceById`), sans requête SQL dédiée.
- Tests des contrôleurs avec la vraie configuration de sécurité (filtres actifs) ; nouveaux tests : 401 sans utilisateur, fil d'actualité avec un vrai jeton.

### Documentation
- Justificatif 1.9.0 : 153 tests (82 back), couverture du back à 97,0 % des lignes et 94,1 % des branches ; tableau Sécurité complété.

## [1.1.0] - 2026-12-07

### Modifications
- La base est créée par deux scripts SQL (`database/01-schema.sql`, `database/02-data.sql`) joués par l'image MySQL au premier démarrage ; Hibernate vérifie le schéma (`ddl-auto=validate`) au lieu de le générer. La classe `DataInitializer` est supprimée. Une base existante continue de fonctionner ; `docker compose down -v` la recrée avec les données de démo.
- Mot de passe : 8 à 72 caractères ASCII, sans accent ni espace. La limite de BCrypt (72 octets) est ainsi garantie par la seule regex ; l'annotation `@MaxUtf8Bytes` et le validateur front `passwordMaxBytes` sont supprimés.
- Les DTO sont rangés en deux sous-paquets : `dto.request` (corps reçus, `…Request`) et `dto.response` (JSON renvoyés, `…Response` ; `PostDto` devient `PostResponse`, etc.). Le JSON échangé ne change pas.
- Messages 404 en français et sans identifiant technique (« Article introuvable. » au lieu de « Post introuvable (id=7). ») ; la méthode `ResourceNotFoundException.of` est supprimée.
- Requêtes JPA simplifiées : une seule technique contre le N+1 (`JOIN FETCH`, l'`@EntityGraph` de `SubscriptionRepository` devient `findByUserWithTopic`) ; l'article n'est plus joint inutilement aux commentaires ; après la création d'un article ou d'un commentaire, la réponse est construite sans relire la base.
- Sécurité simplifiée, sans changement de comportement : suppression du gestionnaire 403 `JsonAccessDeniedHandler` (jamais déclenché avec un seul rôle) ; le filtre JWT est créé dans `SecurityConfig` au lieu d'être un `@Component`, ce qui supprime le `FilterRegistrationBean` ; retrait des lignes sans effet (`httpBasic`/`formLogin` désactivés, `setDetails`, méthodes `isEnabled()`... de `MddUserDetails`) ; CORS sans `allowCredentials` ni `PATCH`.
- L'utilisateur connecté est obtenu par une seule classe, `CurrentUserService`, au lieu d'une méthode copiée dans trois services. Un compte supprimé depuis la connexion reçoit désormais 401 au lieu de 404.
- JWT simplifié : `JwtService.extractUserId` vérifie et lit le jeton en une fois (renvoie `null` si invalide), au lieu de `isValid` puis `extractUserId` ; le jeton ne contient plus le nom d'utilisateur (inutilisé) ; le contrôle de longueur du secret est laissé à jjwt (`WeakKeyException`).

### Documentation
- Justificatif : rapports de couverture (JaCoCo et Jest), annexes A à F repérées dans le document, conformité RGPD dans la revue technique (#26).
- README : génération de la Javadoc du back (`./mvnw javadoc:javadoc`).
- Javadoc corrigée pour le jeton renvoyé après la mise à jour du profil (#25).

## [1.0.1] - 2026-12-02

### Corrections
- Une URL inconnue de l'API répond 404 et un corps qui n'est pas du JSON répond 415 (500 auparavant) (#22).
- Un mot de passe de plus de 72 octets (limite de BCrypt) est refusé avec un message clair, côté front et côté back (500 auparavant) (#22).
- Typographie : apostrophes droites et suppression des tirets cadratins (#21).

## [1.0.0] - 2026-12-01

Première version livrée du MVP MDD pour ORION.

### Fonctionnalités
- Inscription, connexion par e-mail ou nom d'utilisateur, session persistante, déconnexion.
- Profil : modification de l'e-mail, du nom et du mot de passe ; liste des abonnements et désabonnement.
- Thèmes : liste et abonnement (bouton inactif « Déjà abonné »).
- Fil d'actualité des thèmes suivis, trié du plus récent au plus ancien, ordre inversable.
- Articles : liste, création, détail avec commentaires ; ajout de commentaires.
- Interface responsive conforme aux maquettes Figma, accessible au clavier.

### Technique
- API REST Spring Boot 4.2 (Java 21) en couches, sécurisée par JWT HS256 et BCrypt ; erreurs JSON homogènes.
- Front Angular 22 : composants standalone, signals, `OnPush`, écrans chargés à la demande.
- MySQL 8.4 via Docker Compose, jeu de données de démonstration.
- Tests : 75 tests back (JUnit 5, Mockito, 95 % des lignes), 62 tests front (Jest, 94 %), 6 parcours Cypress ; CI GitHub Actions.
- Audit Lighthouse : 100 en accessibilité, bonnes pratiques et SEO sur tous les écrans.

### Historique des étapes
| Étape | Contenu | Pull request |
|-------|---------|--------------|
| 1 | Analyse des spécifications et du code existant | #2 |
| 2 | Architecture logicielle et contrat d'API | #4 |
| 3 | Environnement de développement (Docker, JPA, jeu de données) | #6 |
| 4 | Premier parcours de bout en bout (thèmes) ; montée de version Angular 14 → 22 et Spring Boot 2.7 → 4.2 ; justificatif v1.0 | #8, #9, #10 |
| 5 | Fonctionnalités principales (authentification, profil, abonnements, fil, articles, commentaires) | #12 |
| 6 | Mise en forme graphique, sécurité, conformité Figma et accessibilité | #14, #15, #16 |
| 7 | Tests, revue technique et documentation | #18 |
| 8 | Nettoyage, audit Lighthouse, préparation de la release | #20 |

[1.1.1]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.1.1
[1.1.0]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.1.0
[1.0.1]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.0.1
[1.0.0]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.0.0
