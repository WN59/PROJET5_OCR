# PROJET5_OCR — MDD (Monde de Dév)

Réseau social technique : **Angular 22** + **Spring Boot 4.2** + **MySQL 8.4**.

## Prérequis

- Node.js **≥ 24.15** (ou ≥ 22.22.3) — requis par Angular CLI 22  
- Docker / Docker Compose, **Java 21+**, Maven 3.8+

## Démarrage

```bash
cp .env.example .env   # optionnel
docker compose up -d
cd back && mvn spring-boot:run    # :8080
cd front && npm install && npm start   # :4200 (proxy /api → 8080)
```

| Outil | URL |
|-------|-----|
| Front | http://localhost:4200 |
| API | http://localhost:8080 |
| phpMyAdmin | http://localhost:8081 |

Seed (mot de passe commun `Password1!`) :
`alice` · `bob` · `charlie` · `diana`  
6 thèmes · 10 articles · 10 commentaires (feeds différents selon les abonnements).

Ordre : **Docker (MySQL) avant le back**.  
Pour **rejouer le seed** (base déjà peuplée) :

```bash
docker compose down -v
docker compose up -d
# puis relancer le back
```

### Parcours UI actuel (5.1 → 5.5)

1. http://localhost:4200 → **Se connecter** (`alice` / `Password1!`) ou **S’inscrire**
2. **Thèmes** → s’abonner / se désabonner
3. **Fil d’actualité** → articles des thèmes suivis (tri date)
4. **Articles** → lire / créer un article + commentaires
5. **Mon profil** → voir / retirer les abonnements

### Postman

Importer `postman/MDD_API.postman_collection.json` + `postman/Local.postman_environment.json`  
(détails : [`postman/README.md`](postman/README.md)).

## Documentation

| Fichier | Contenu |
|---------|---------|
| [`docs/Justificatif_choix_techniques.odt`](docs/Justificatif_choix_techniques.odt) | Livrable OCR (choix techniques) |
| [`docs/Spécifications+fonctionnelles.pdf`](docs/Spécifications+fonctionnelles.pdf) | Specs métier |
| [`docs/Contraintes+techniques.pdf`](docs/Contraintes+techniques.pdf) | Contraintes stack |

Notes de travail : `local/` (hors Git).

## Git

`main` · `develop` · `feature/...`
