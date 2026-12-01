# Architecture STAGIA

## Vue générale

- Angular 21 fournit l'interface utilisateur et appelle une API REST.
- Spring Boot 4.2 fournit les contrôleurs, services métier, sécurité JWT et accès JPA.
- PostgreSQL stocke les utilisateurs, profils, offres, candidatures et notifications.

## Backend

Organisation: `controller -> service -> repository -> entity/dto`.

Principales entités: `AppUser`, `Student`, `Company`, `InternshipOffer`, `InternshipApplication`, `Notification`.

La sécurité utilise un filtre JWT, Spring Security, rôles `STUDENT`, `COMPANY`, `ADMIN` et vérification d'appartenance dans les services métier.

## Frontend

- Standalone Angular components.
- Route guards fonctionnels par rôle.
- Interceptor Bearer.
- Services centralisés pour authentification, offres, profils et HTTP.
- Landing page publique et routes privées protégées.

## Déploiement logique

Frontend et backend sont indépendants. Un reverse proxy peut exposer les deux domaines; CORS doit être configuré via `APP_CORS_ALLOWED_ORIGINS`.
