# Audit STAGIA

Date: 25 novembre 2026

## 1. Périmètre vérifié

Audit du dépôt existant `/home/eya/gestion-stages-v2`, comprenant le backend Spring Boot, le frontend Angular, Docker Compose et les tests présents. Les modifications frontend préexistantes dans les écrans d'authentification et les routes ont été préservées.

## 2. Architecture réellement utilisée

- Backend: Java 21, Spring Boot 4.2.0, Gradle, Spring MVC, Spring Data JPA, Spring Security, Validation, JWT (JJWT 0.13.0).
- Base: PostgreSQL via SQL JDBC. Docker Compose fournit PostgreSQL 17.
- Frontend: Angular 21.2, standalone components, TypeScript, RxJS, `HttpClient`, guards fonctionnels et interceptor HTTP.
- Communication: API REST sur `http://localhost:8080`; frontend sur le port Angular fourni par `ng serve`.
- Authentification: JWT Bearer stocké dans `sessionStorage`, filtre Spring JWT et autorisations par rôle.

## 3. État fonctionnel identifié

### Backend disponible
- Inscription STUDENT/COMPANY et connexion.
- Profils étudiant et entreprise.
- Création, modification, publication et suppression d'offres.
- Offres publiques en lecture.
- Candidature étudiant, retrait, consultation par étudiant, consultation par offre pour les entreprises et mise à jour du statut.
- Endpoints administrateur: utilisateurs, entreprises, offres, candidatures, dashboard.
- Vérifications d'appartenance sur les offres et candidatures.

### Frontend disponible
- Connexion et inscription.
- Profil étudiant.
- Profil entreprise.
- Gestion des offres entreprise.
- Gestion des candidatures entreprise.
- Placeholder administrateur; les principales vues privées ne sont pas toutes présentes.

## 4. Problèmes prioritaires

### Sécurité
- Le secret JWT et les identifiants PostgreSQL sont stockés en clair dans `application.properties` et doivent être externalisés.
- La configuration CORS est codée en dur.
- Le filtre JWT ne renvoie pas explicitement 401 pour un JWT invalide sur un endpoint protégé.
- Aucun mécanisme central de gestion des exceptions HTTP n'est visible.
- Aucun endpoint réel de profil mot de passe, vérification email, récupération de mot de passe ou notification.
- Aucun fichier upload sécurisé: les champs `cvUrl` acceptent des URLs textuelles.
- Le JWT est conservé en `sessionStorage`, qui reste vulnérable au XSS; une CSP devrait être ajoutée.

### Backend
- Les offres publiées ne vérifient pas la date limite ni leur expiration côté `getPublishedOffers`.
- Pas de pagination, recherche ou tri côté offre/candidature/administration.
- Le dashboard étudiant et entreprise n'existe pas sous forme de réponses dédiées.
- Pas de notification persistée.
- Pas de migrations versionnées; `ddl-auto=update` est utilisé.
- Pas d'entité document dédiée ni stockage abstrait.
- Pas de tests Spring complets malgré un test de contexte existant.
- `System.out.println` temporaire dans `AuthController`.
- Certaines exceptions génériques peuvent produire des réponses incohérentes selon Spring.

### Frontend
- Le backend doit fournir des types compatibles avec les modèles TypeScript existants.
- Plusieurs vues utilisent encore des styles locaux et aucune identité globale robuste n'est centralisée.
- Il n'existe pas de landing page STAGIA complète.
- Pas de dashboard étudiant réel, pas de suivi des candidatures, pas de catalogue public d'offres complet.
- Dashboard entreprise incomplet.
- Administration seulement sous forme de placeholder.
- Les données réelles ne sont pas centralisées avec des URL de base configurables.
- Pas d'interceptor de gestion globale 401/403/0 ni d'états unifiés.
- L'inscription de type entreprise doit permettre `companyName`, absent de l'interface actuelle.

### Base de données
- Relations principales présentes: utilisateurs, étudiants, entreprises, offres, candidatures.
- Pas de notifications ni documents persistants.
- Pas d'index métier explicitement visibles hors clés JPA.
- Contraintes d'unicité candidature étudiant/offre absente dans le schéma malgré vérification applicative.
- Pas de migration Flyway/Liquibase.

## 5. Tests et compilation

- `./gradlew test`: succès. Le test rapporté est principalement un test de contexte.
- `npm run build`: succès avec trois avertissements de budgets CSS dépassés.
- Aucun test end-to-end exécuté.
- Aucun démarrage PostgreSQL/backend/frontend intégré exécuté pendant l'audit initial.

## 6. Risques techniques

- Secrets publiés dans le dépôt.
- `ddl-auto=update` peut masquer une dérive de schéma.
- Les offres expirées restent potentiellement listées.
- Une double candidature peut rester possible sous concurrence en l'absence de contrainte unique.
- Les CV ne sont pas encore des fichiers sécurisés, seulement des chaînes de texte.
- Le frontend contient des URL absolues vers localhost dans plusieurs services.
