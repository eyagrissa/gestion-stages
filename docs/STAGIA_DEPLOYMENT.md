# Déploiement STAGIA

## Variables obligatoires

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_JWT_SECRET`: secret base64 compatible HMAC suffisamment long
- `APP_JWT_EXPIRATION`
- `APP_CORS_ALLOWED_ORIGINS`
- `SERVER_PORT`

## PostgreSQL

Ne pas supprimer une base existante ni restaurer des données sans sauvegarde. Garder `SPRING_JPA_DDL_AUTO=update` uniquement pour la période de migration; viser `validate` après stabilisation.

## Docker Compose

`docker compose up -d postgres` utilise les variables du `.env` local.

## Production

- Fournir des secrets via un coffre ou l'environnement du serveur.
- Utiliser HTTPS partout.
- Préférer PostgreSQL géré avec sauvegardes.
- Ajouter un reverse proxy pour frontend/backend.
- Désactiver `spring.jpa.open-in-view`.
- Ajouter Flyway avant une évolution du schéma en production.
- Exécuter les builds avant toute mise en ligne.
