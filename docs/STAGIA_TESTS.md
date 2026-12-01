# Tests STAGIA

## Résultats exécutés

### Backend
- `./gradlew test` : succès avec les variables PostgreSQL locales configurées.
- `./gradlew build` : succès.
- Test disponible: contexte Spring Boot `BackendApplicationTests`.
- Le test initial échouait avec les valeurs de défaut non configurées; il a été relancé avec les identifiants locaux existants.

### Frontend
- `npm run build` : succès.
- Quatre avertissements de budget CSS de composants dépassés, sans erreur de compilation.

### Intégration
- PostgreSQL 5432 : disponible.
- Backend courant démarré temporairement sur 8081 avec le code du dépôt courant et répondu HTTP 200 sur `/api/offers`.
- Port 8080 déjà occupé par un backend provenant de `/home/eya/gestion-stages (copie)`.
- Frontend Angular déjà servi sur 4200 depuis `/home/eya/gestion-stages (copie)`; une build du dépôt courant a été vérifiée mais le serveur courant n'a pas été remplacé.

## Tests manuels demandés mais non automatisés

- Scénarios étudiants complets.
- Scénarios entreprise complets.
- Scénarios administrateur.
- Tests JWT absent/invalide/mauvais rôle.
- Upload de CV réel.
- Responsive sur plusieurs périphériques.
