# Changelog

Toutes les évolutions notables du projet MDD. Format inspiré de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/), versions selon [SemVer](https://semver.org/lang/fr/).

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

[1.0.1]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.0.1
[1.0.0]: https://github.com/WN59/PROJET5_OCR/releases/tag/v1.0.0
