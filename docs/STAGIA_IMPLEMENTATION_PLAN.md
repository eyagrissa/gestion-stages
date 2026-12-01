# Plan d'implémentation STAGIA

## Ordre d'exécution

1. Sécuriser la configuration et supprimer les secrets versionnés.
2. Centraliser les erreurs backend et renforcer JWT/Security.
3. Compléter les dashboards backend et les statistiques.
4. Ajouter notifications persistées et gestion des fichiers sécurisée.
5. Corriger les règles offres/candidatures, expiration et unicité concurrente.
6. Compléter les espaces étudiant, entreprise et administrateur Angular.
7. Ajouter landing page, navigation globale, responsive design et états UI.
8. Ajouter tests backend/frontend et scénarios d'intégration.
9. Produire l'intégration Docker et la documentation.

## Phase A — Sécurité priorité P0

- Externaliser datasource, JWT, CORS et paramètres fichiers via variables d'environnement.
- Conserver des valeurs locales par défaut non sensibles.
- Ajouter une gestion centralisée `ProblemDetail`/exceptions Spring.
- Intercepter les JWT invalides sur les endpoints protégés.
- Empêcher le statut ADMIN à l'inscription.
- Ajouter le contrôle du dernier administrateur avant désactivation/suppression.
- Retirer les journaux de données sensibles.

Critères: aucun secret réel dans les propriétés, 401 cohérent pour token absent/invalide, rôle vérifié backend.

## Phase B — Domaine backend

- Filtrer les offres expirées/inactives des listes publiques.
- Ajouter pagination/recherche/sorting aux offres et listes administrateur.
- Ajouter contrainte unique `(student_id, offer_id)` à la candidature.
- Ajouter dashboard étudiant réel.
- Ajouter dashboard entreprise réel.
- Compléter les compteurs administrateur actifs/inactifs/répartition statuts.
- Ajouter notifications persistées avec utilisateur, type, message, lecture et ressource.
- Ajouter endpoints de notification.

Critères: données agrégées issues des repositories, règles d'expiration et propriété vérifiées.

## Phase C — Fichiers

- Ajouter stockage local abstrait pour CV/logos/photos/lettres.
- Vérifier signature PDF/MIME, extension autorisée et taille maximale.
- Générer des noms aléatoires.
- Retourner des identifiants de téléchargement, jamais de chemin absolu.
- Restreindre les téléchargements au propriétaire et aux rôles autorisés.

Critères: PDF seulement pour CV, MIME cohérent, accès refusé hors propriété.

## Phase D — Frontend

- Créer des composants shell: navbar publique, sidebar privée, header, états loading/empty/error.
- Landing page publique avec offres récentes réelles si disponibles.
- Catalogue d'offres, détail, recherche et candidatures étudiant.
- Suivi des candidatures étudiant.
- Dashboard étudiant réel.
- Dashboard entreprise réel et réception des candidatures.
- Administration réelle: dashboard, utilisateurs, entreprises, offres, candidatures.
- Ajouter gestion centralisée des erreurs HTTP et redirection 401.
- Remplacer les URL absolues par un environnement Angular.

Critères: aucune route sensible sans guard et backend autorisé, aucun chiffre fictif, toutes les actions visibles sont actives.

## Phase E — Qualité

- Ajouter tests unitaires des services métier.
- Ajouter tests sécurité MockMvc ou Slice appropriés à Spring Boot 4.
- Ajouter tests repository en PostgreSQL/Testcontainers si Docker est disponible.
- Ajouter tests Angular pour services, guards et composants critiques.
- Ajouter scripts de vérification end-to-end manuels documentés.

## Phase F — Base de données

- Décider Flyway ou migrations Spring SQL versionnées.
- Ajouter notification/documents avec contraintes FKs.
- Ajouter index recherche, offres par statut/date, candidatures et utilisateurs.
- Conserver `ddl-auto=validate` après stabilisation du schéma.

## Critères d'acceptation finaux

- Backend et frontend compilent sans erreur connue.
- Authentification, rôles, profils, offres, candidatures et administration fonctionnent via API.
- Toutes les données de dashboards proviennent du backend.
- Aucun bouton principal statique.
- Responsive testé sur les largeurs principales.
- Documentation de lancement, API, tests, architecture et déploiement disponible.
