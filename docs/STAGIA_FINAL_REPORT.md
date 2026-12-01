# Rapport final STAGIA

Date: 25 novembre 2026

## A. Résumé

Une reprise substantielle a été effectuée: audit complet, plan d'implémentation, sécurisation de configuration, gestion centralisée des erreurs, expiration des offres, notifications persistées, dashboards backend réels et nouvelle landing page Angular. La plateforme reste partiellement complète: plusieurs écrans privés avancés et les fichiers binaires ne sont pas finalisés.

## B. Fonctionnalités

- Audit: COMPLETED AND TESTED
- Documents d'audit: COMPLETED AND TESTED
- Inscription STUDENT/COMPANY: COMPLETED AND TESTED only at code/compilation level; live E2E not completed
- Connexion JWT: IMPLEMENTED BUT NOT FULLY TESTED
- Autorisations backend: IMPLEMENTED BUT NOT FULLY TESTED
- Profils étudiant/entreprise: IMPLEMENTED BUT NOT FULLY TESTED
- Offres: IMPLEMENTED BUT NOT FULLY TESTED
- Candidatures: IMPLEMENTED BUT NOT FULLY TESTED
- Dashboard étudiant backend: COMPLETED AND TESTED by build/context
- Dashboard entreprise backend: COMPLETED AND TESTED by build/context
- Dashboard administrateur backend: IMPLEMENTED BUT NOT FULLY TESTED
- Notifications persistées: IMPLEMENTED BUT NOT FULLY TESTED
- Upload CV réel: NOT COMPLETED
- Pages étudiant candidature/catalogue frontend: NOT COMPLETED
- Dashboard entreprise complet: NOT COMPLETED
- Administration frontend: NOT COMPLETED
- Landing page: COMPLETED AND TESTED by Angular build
- Responsive design landing/auth: IMPLEMENTED BUT NOT FULLY TESTED

## C. Backend

Ajouts/modifications: sécurité CORS/JWT configuration, gestion centralisée des erreurs, filtres d'expiration, repositories de compteurs, endpoints dashboards, notifications et contrôleur notification. Endpoints existants préservés.

Résultats: `./gradlew test` succès avec PostgreSQL local; `./gradlew build` succès; démarrage temporaire sur 8081 réussi.

## D. Frontend

Ajout: landing page STAGIA, root routes, rôle de compte entreprise dans l'inscription. Écrans existants préservés: connexion, inscription, profil étudiant, profil/gestion offres entreprise. Build Angular réussi avec avertissements CSS de budget.

## E. Base de données

PostgreSQL 14 local disponible sur 5432. Entité Notification ajoutée. Contrainte unique candidature/offre déjà présente côté entité. Aucun migrationnaire Flyway/Liquibase ajouté; `ddl-auto=update` reste temporaire.

## F. Sécurité

- BCrypt, JWT, rôles Spring Security et guards Angular conservés.
- `APP_JWT_SECRET`, datasource et CORS externalisés.
- Erreurs HTTP centralisées.
- Vérification d'appartenance des offres/candidatures conservée.
- Problèmes restants: secrets historiques potentiels déjà retirés du fichier actuel, XSS via sessionStorage, upload sécurisé, contrôle dernier administrateur, tests sécurité automatisés.

## G. UI/UX

Landing page STAGIA et route racine refondues. Authentification et espaces existants conservent leurs styles locaux. Le responsive n'a pas été validé visuellement sur tous les périphériques.

## H. Tests

- `./gradlew test`: succès avec variables locales.
- `./gradlew build`: succès.
- `npm run build`: succès.
- Backend courant démarré sur 8081 et `/api/offers` répondu HTTP 200.
- PostgreSQL `pg_isready`: disponible.
- E2E navigateur, MockMvc, sécurité JWT automatisée et tests CV non exécutés.

## I. Problèmes restants

1. Upload réel CV/logo/photo/lettre absent.
2. Administration frontend toujours placeholder.
3. Manque catalogue étudiant et suivi candidature frontend complet.
4. Pagination/recherche/tri non généralisés.
5. Pas de Flyway/Liquibase.
6. Compteur inactifs/dashboard admin incomplets sur certaines axes UI.
7. Aucun email réel sans configuration externe.
8. Serveur 8080 appartient à une autre copie du projet; ne pas remplacer sans autorisation du contexte.

Solutions proposées dans le plan d'implémentation.

## J. Instructions de lancement

Voir `README.md`, `STAGIA_DEPLOYMENT.md` et `STAGIA_API.md`.

Important: ne pas démarrer une seconde instance sur 8080 tant que le processus de l'autre copie n'a pas été identifié comme obsolète.

## K. État final

**Functional with known limitations**

Le backend compile, démarre avec PostgreSQL et expose les API principales; le frontend compile et fournit la landing page/les écrans existants. Les tests E2E et la finalisation de tous les écrans privés/document binaire restent incomplets.

## Actualisation vérifiée — 1 décembre 2026

### Ajouts réellement implémentés
- Catalogue étudiant Angular paginé avec recherche/filtres et détail d’offre.
- Candidatures étudiant: dépôt, consultation, timeline et retrait selon le workflow backend.
- Dashboard étudiant avec compteurs réels et données PostgreSQL.
- Dashboard entreprise réel, gestion des candidatures reçues et routes profil/offres.
- Administration Angular réelle: dashboard, utilisateurs, entreprises, offres et candidatures.
- Recherche/pagination backend des offres publiques.
- Contrôle du dernier administrateur actif.
- Flyway avec migrations additives; PostgreSQL n’a pas été recréé.
- Entité, API et migration du dossier pédagogique séparé de la candidature.
- Stockage privé des documents avec UUID, types autorisés, limite de taille et contrôle d’accès.
- Notifications persistées conservées avec email SMTP optionnel.

### Résultats exécutés
- `./gradlew clean build`: succès avec profil de test H2 isolé.
- `npm run build`: succès; seuls les avertissements CSS de budget existants restent.
- Aucun test E2E, MockMvc ou capture responsive n’est déclaré réussi.

### Limitations honnêtes
- Le workflow pédagogique dispose d’un socle backend mais ses écrans Angular dédiés restent à finaliser.
- La lecture sécurisée des CV doit être liée à chaque candidature pour garantir l’autorisation sans exception globale.
- E2E navigateur, tests JWT complets et validation visuelle multi-appareils restent à exécuter.

## Authentification JWT + OTP — actualisation vérifiée

### Implémenté
- Vérification email obligatoire pour les nouveaux comptes.
- OTP à 6 chiffres SecureRandom, empreinte HMAC-SHA256, expiration cinq minutes, usage unique et cinq tentatives.
- Renvoi limité à 60 secondes avec invalidation de l’ancien code.
- Connexion refusée avant vérification ou si compte désactivé.
- Entreprise conservant son statut de validation administratif distinct.
- Page Angular de vérification professionnelle avec collage, countdown et gestion des erreurs.
- Configuration SMTP exclusivement par variables `MAIL_*`; échec SMTP explicite.
- Migration additive V3, sans suppression ni réinitialisation des données existantes.

### Tests réellement exécutés
- `./gradlew clean test`: succès.
- `./gradlew build`: succès.
- `npm run build`: succès avec avertissements CSS de budget non bloquants.
- E2E navigateur JWT/OTP non exécuté dans cette session.

## Audit OTP de sécurité — 1 décembre 2026

### Corrections vérifiées
- Le secret HMAC OTP n’a plus de valeur par défaut; démarrage refusé si absent/faible.
- Les tentatives sont persistées dans une transaction séparée avec verrou pessimiste.
- La cinquième tentative incorrecte persiste `attempts=5` et verrouille définitivement le code.
- Code utilisé, expiré, bloqué et compte déjà vérifié sont rejetés.
- Le renvoi respecte 60 secondes et ne remplace l’ancien OTP qu’après validation du nouvel envoi SMTP.
- Le JWT refuse les comptes dont l’email n’est pas vérifié.
- Les entreprises restent soumises à la validation administrative indépendante.
- Secret JWT sans fallback et validé au démarrage.

### Résultats réels
- `./gradlew clean test`: succès, 16 tests.
- `./gradlew build`: succès.
- `npm run build`: succès; seuls des avertissements de budget CSS restent.
- Aucun serveur 8080 démarré, aucune base PostgreSQL réinitialisée ou modifiée.

## Audit global de conformité — 1 décembre 2026

### Modèle de conception
- Aucun diagramme UML original versionné n’a été trouvé.
- Modèle de référence créé dans `docs/STAGIA_CLASS_MODEL.md` à partir des entités JPA et des spécifications.
- Relations principales, cardinalités et écarts documentés.

### Corrections de conformité
- Suppression d’une offre avec candidatures bloquée.
- Pagination publique corrigée pour les offsets hors limite.
- Migrations Flyway V1/V2/V3 rendues plus défensives.
- Workflow pédagogique doté de transitions ordonnées et de DTO sécurisé.
- Pages étudiant/entreprise/admin reliées aux dossiers de stage.
- Téléversement logo entreprise intégré.
- Test Angular obsolète corrigé.

### Validation
- `./gradlew clean test`: succès.
- `./gradlew build`: succès.
- `npm run build`: succès.
- `npm test -- --watch=false`: succès, 2 tests Angular.

### Limites restantes
- Pas de diagramme UML original à valider.
- Pas d’E2E navigateur réel ni de SMTP externe exécuté.
- Responsive visuel multi-appareil non photographié/automatisé.
