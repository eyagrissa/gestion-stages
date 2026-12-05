# STAGIA

Plateforme de gestion des stages avec backend Spring Boot, frontend Angular 21 et PostgreSQL.

## Prérequis

- Java 21
- PostgreSQL 14+ (ou Docker Compose)
- Node.js compatible Angular 21
- Gradle wrapper inclus

## Backend

```bash
cd backend/backend
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/gestion_stages
export SPRING_DATASOURCE_USERNAME=stage_admin
export SPRING_DATASOURCE_PASSWORD='<mot-de-passe>'
export APP_JWT_SECRET='<secret-base64-ou-hex-fort>'
./gradlew bootRun
```

Backend par défaut sur `http://localhost:8080`.

## Frontend

```bash
cd frontend
npm install
npm start
```

Frontend par défaut sur `http://localhost:4200`.

## PostgreSQL avec Docker

Créer un fichier `.env` local à partir des variables suivantes sans publier les secrets:

```dotenv
POSTGRES_DB=gestion_stages
POSTGRES_USER=stage_admin
POSTGRES_PASSWORD=<mot-de-passe>
POSTGRES_PORT=5432
```

Puis: `docker compose up -d postgres`.

## Vérifications

```bash
cd backend/backend && ./gradlew test && ./gradlew build
cd frontend && npm run build
```

Documentation détaillée dans `docs/`.

## Configuration email (Gmail SMTP)

- `SPRING_FLYWAY_ENABLED=true`
- `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true`
- `APP_FILES_STORAGE_DIR=./uploads`
- `APP_FILES_MAX_SIZE=10485760`
- `MAIL_HOST=smtp.gmail.com`
- `MAIL_PORT=587`
- `MAIL_USERNAME=<adresse-gmail>`
- `MAIL_PASSWORD=<mot-de-passe-d-application-google>`
- `MAIL_SMTP_AUTH=true`
- `MAIL_SMTP_STARTTLS_ENABLE=true`
- `MAIL_FROM=<adresse-gmail>`
- `APP_MAIL_DEV_FALLBACK=false` (défaut; ne pas l’activer pour une vraie vérification email)
- `APP_OTP_SECRET=<secret-aleatoire-de-32-octets-minimum>`

Configurez ces variables dans le terminal qui lance le backend, sans les commiter. Le serveur démarre sans SMTP, mais l’inscription et la réinitialisation de mot de passe échouent explicitement tant que l’envoi email n’est pas configuré; aucun faux code de vérification n’est exposé. Les fichiers restent hors du répertoire public.
