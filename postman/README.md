# Postman — MDD API

## Import

1. Ouvre Postman → **Import**
2. Sélectionne :
   - `MDD_API.postman_collection.json`
   - `Local.postman_environment.json`
3. Choisis l’environnement **MDD Local** en haut à droite

## Prérequis

- Docker MySQL up
- Back Spring Boot sur `:8080`

## Parcours de test

1. **Auth → Login (alice)** — enregistre le JWT automatiquement  
2. **Auth → Me** — vérifie profil + abonnements  
3. **Topics → List topics** — remplit `topicId`  
4. **Topics → Subscribe** / **Unsubscribe**

Comptes seed : `alice` / `bob` — mot de passe `Password1!`

## Note MCP

La sync cloud Postman via MCP nécessite une **API Key Postman valide** dans Cursor.  
En attendant, ces fichiers JSON restent la source locale à importer.
