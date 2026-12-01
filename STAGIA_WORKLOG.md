# STAGIA Worklog

## Phase 1 — Audit complet

### Terminée
- Lecture de `README.md` et des documents sous `docs/`.
- Inventaire des entités, repositories, services, contrôleurs, routes Angular et composants existants.
- Validation des relations principales et des contrats API documentés.

### Checklist initiale
- [ ] Stabiliser backend, sécurité et base PostgreSQL.
- [ ] Ajouter les migrations versionnées avec préservation des données.
- [ ] Finaliser les écrans étudiant (dashboard, catalogue, détail, candidatures, suivi).
- [ ] Finaliser les écrans entreprise (dashboard, profil, offres, candidatures).
- [ ] Créer l'administration Angular réelle.
- [ ] Implémenter le workflow pédagogique.
- [ ] Implémenter la gestion réelle des documents.
- [ ] Finaliser notifications et email optionnel.
- [ ] Renforcer JWT, XSS, CSRF/architecture, autorisations et fichiers.
- [ ] Ajouter tests backend/frontend et intégration.
- [ ] Mettre à jour toute la documentation.

### Constats Phase 1
- Backend: Spring Boot + JPA, Spring Security JWT, rôles STUDENT/COMPANY/ADMIN déjà présents.
- Les offres, candidatures, notifications, profils et dashboards backend existent partiellement.
- Contrainte unique candidature/offre présente côté entité; vérifier le schéma réel avant validation.
- Frontend: Angular standalone, landing page, login/register, profil étudiant, pages entreprise existantes; administration encore placeholder.
- Points manquants critiques: catalogue/detail/suivi étudiant frontend, administration Angular, pagination, fichiers réels, workflow pédagogique, migrations Flyway/Liquibase, tests de sécurité.
- Aucun retraitement arbitraire des données ou des processus serveur effectué.

### Prochaine tâche exacte
- Exécuter les builds/tests actuels et inventorier les erreurs et écarts, puis commencer la stabilisation backend/base de données.

## Résultats de référence — 1 décembre 2026
- `./gradlew test` : succès.
- `./gradlew build` : succès (état initial confirmé).
- `npm run build` : succès avec quatre avertissements de budget CSS.
- `git status` : aucun fichier suivi modifié avant les interventions; seul le worklog était non suivi.

## Session finale — 1 décembre 2026

### Réalisations backend
- Flyway ajouté avec une migration additive baseline et migration dossier de stage.
- Recherche/pagination/filtre des offres publiée.
- Liste entreprise des candidatures reçues ajoutée.
- Contrôle du dernier administrateur actif ajouté.
- Workflow de candidature avec transitions strictes.
- Entité `InternshipRecord`, repository, service et endpoints du cycle pédagogique ajoutés.
- Stockage privé des documents avec noms UUID, validation PDF/image, limite de taille et contrôle d’accès ajouté.
- SMTP rendu optionnel et notifications persistées reliées à l’email.
- Test H2 isolé ajouté pour éviter les dépendances PostgreSQL dans les tests.

### Réalisations frontend
- Dashboard étudiant connecté aux données réelles.
- Catalogue paginé avec recherche/filtres.
- Détail d’offre et formulaire de candidature.
- Suivi des candidatures avec timeline et retrait autorisé.
- Dashboard entreprise, profil entreprise existant, offres existantes et candidatures reçues intégrés aux routes.
- Administration Angular réelle avec dashboard, utilisateurs, entreprises, offres et candidatures.

### Validations exécutées
- `./gradlew clean build` : succès.
- `npm run build` : succès; quatre avertissements de budget CSS préexistants/ne bloquants.
- PostgreSQL réel n’a pas été recréé ni modifié destructivement.
- Aucun processus serveur existant n’a été arrêté ou remplacé.

### Limites restantes à confirmer
- Tests MockMvc/E2E navigateur non exécutés.
- Contrôle visuel responsive multi-appareils non automatisé.
- Téléchargement CV lié explicitement à une candidature reste à renforcer avec métadonnées document par candidature.
- Les interfaces frontend du workflow pédagogique ne sont pas encore fournies; les endpoints backend sont disponibles.
- Aucune migration destructrice n’a été appliquée; `ddl-auto=update` reste temporaire.

## Authentification JWT + OTP — 1 décembre 2026
- Audit AuthController/AuthService/Jwt/Security/Angular terminé.
- Bugs corrigés: absence emailVerified, aucune preuve email, login possible immédiatement, EmailService SMTP silencieux.
- OTP HMAC-SHA256 SecureRandom, 6 chiffres, 5 minutes, 5 tentatives, renvoi 60 secondes.
- Migration additive V3 créée; comptes historiques conservés et marqués vérifiés pour compatibilité.
- Page Angular `/verify-email` créée avec masquage email, collage, countdown et erreurs.
- Tests backend OTP exécutés avec succès.
- `./gradlew clean test`: succès.
- `./gradlew build`: succès.
- `npm run build`: succès; avertissements CSS existants uniquement.

## Audit OTP sécurité — 1 décembre 2026
- `EmailOtpService`: suppression du fallback OTP, validation secret au démarrage.
- Ajout `OtpAttemptService` avec `REQUIRES_NEW` et persistance `saveAndFlush`.
- Blocage à cinq tentatives avec `used=true`.
- SMTP déplacé avant remplacement du hash OTP.
- Test JPA réel ajouté dans `OtpAttemptTransactionTests`.
- Tests filtre JWT non vérifié et entreprise non approuvée ajoutés.
- Secret JWT validé, sans secret par défaut.
- Hibernate aligné sur `validate`; Flyway assure les migrations.
- Résultats: 16 tests backend verts; build backend vert; build Angular vert.

## Audit global de conformité — 1 décembre 2026
- Aucun UML original trouvé; modèle reconstitué dans `docs/STAGIA_CLASS_MODEL.md`.
- Écart majeur documenté: encadrant/jury sont des champs texte, pas des entités.
- Énumération ApplicationStatus dupliquée signalée; implémentation active utilise `enums.ApplicationStatus`.
- Offre protégée contre suppression avec candidatures.
- Pagination hors bornes corrigée.
- Flyway V1/V2/V3 rendu défensif pour bases fraîches et existantes.
- Workflow pédagogique: transitions strictes, réponses DTO, écrans étudiant/entreprise/admin.
- Logo entreprise réel ajouté.
- Tests: 16+ backend verts, build backend vert, build Angular vert, 2 tests Angular verts.
