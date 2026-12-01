# Progression STAGIA

Dernière mise à jour: 1 décembre 2026.

## Terminé
- Audit complet et plan d'implémentation créés.
- Configuration des secrets externalisée avec valeurs locales non sensibles.
- Gestion centralisée des erreurs ajoutée.
- CORS configurable.
- Offres expirées filtrées.
- Notifications persistées ajoutées.
- Dashboards étudiant et entreprise ajoutés.
- Landing page STAGIA créée.
- Routes protées par rôle conservées/améliorées.
- Inscription entreprise avec nom d'entreprise ajoutée côté frontend.
- Backend test/build réussis avec la base locale.
- Angular build réussi.
- Backend courant démarré temporairement sur le port 8081 et sondé avec succès.
- PostgreSQL 5432 vérifié disponible.
- Port 8080 confirmé occupé par un processus provenant de `/home/eya/gestion-stages (copie)`, donc non remplacé.
- Dashboard, catalogue, détail, candidatures et suivi étudiant Angular implémentés.
- Dashboard et candidatures reçues entreprise implémentés; profils/offres conservés.
- Administration Angular remplacée le placeholder.
- Flyway, recherche paginée, workflow candidatures, documents privés, email optionnel et dossier de stage backend ajoutés.
- Builds backend/frontend finalisés avec succès.

## Limitations restantes
- Upload binaire CV, logo et lettre non implémenté: seuls les URL textuels sont disponibles.
- Administration frontend reste un placeholder malgré les endpoints backend réels.
- Catalogue, candidatures étudiant et dashboard étudiant frontend ne sont pas encore toutes reliés à l'UI.
- Pagination/recherche filtrée non implémentée sur toutes les listes.
- Aucun test MockMvc/Security automatisé ajouté pendant cette exécution.
- Aucun test E2E navigateur automatisé ajouté.
