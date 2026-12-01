# Tests STAGIA

## Résultats vérifiés — 1 décembre 2026

### Backend
- `./gradlew clean build` : succès avec H2 de test isolé.

### Frontend
- `npm run build` : succès, quatre avertissements de budget CSS non bloquants.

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

## Non exécutés dans cette session
- MockMvc
- E2E navigateur
- Capture responsive multi-appareil
- Intégration PostgreSQL live
