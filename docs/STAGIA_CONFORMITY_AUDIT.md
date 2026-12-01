# Audit global de conformité STAGIA

Date: 1 décembre 2026

## 1. Diagramme de classes

Aucun diagramme UML original n’était versionné dans le dépôt. Aucun fichier `.puml`, `.drawio`, `.mmd`, image UML ou PDF de conception n’a été trouvé.

Un modèle de référence Mermaid a été créé dans `docs/STAGIA_CLASS_MODEL.md` à partir du code JPA réel, des spécifications et des parcours métier.

## 2. Modèle JPA vérifié

- `AppUser` 1..1 avec rôle, activation, vérification email.
- `Student` 0..1 associé à `AppUser`.
- `Company` 0..1 associé à `AppUser`, avec validation administrative indépendante.
- `InternshipOffer` 1..* côté entreprise.
- `InternshipApplication` unique sur `(student_id, offer_id)`.
- `InternshipRecord` 0..1 associé à une candidature.
- `Notification` reliée à un utilisateur.
- `EmailOtp` relié à un utilisateur avec empreinte HMAC.

## 3. Écarts identifiés et corrigés

- Absence de diagramme original: écart documentaire explicité, modèle reconstitué.
- Énumération `ApplicationStatus` dupliquée dans `entity` et `enums`: l’implémentation active utilise `enums.ApplicationStatus`; aucune importation active de la copie du package entity n’est utilisée.
- Encadrant pédagogique et jury étaient représentés par des champs texte; aucun modèle utilisateur de jury distinct n’était prévu dans les sources existantes.
- Documents de stage/soutenance n’ont pas de métadonnées persistantes dédiées; les accès utilisent l’architecture privée existante.
- La suppression d’offre permettait des suppressions incohérentes avec des candidatures: contrôle ajouté.
- Pagination publique pouvait construire une sous-liste hors borne: protection ajoutée.
- Migrations V1/V2/V3 pouvaient échouer sur une base fraîche avant création JPA: blocs défensifs ajoutés.
- Le dossier de stage n’avait aucun écran Angular: pages étudiant, entreprise et vue administration ajoutées.
- Le workflow pédagogique n’avait aucune validation d’ordre: contrôles de statut ajoutés.

## 4. Parcours vérifiés

- Authentification OTP: inscription, hash BCrypt, OTP, tentative, renvoi, login vérifié.
- Catalogue: API recherche/pagination reliée à l’UI Angular.
- Candidature: détection double candidature, profil et CV reliés.
- Entreprise: offres, candidatures reçues, changement de statut selon transitions.
- Administration: utilisateurs, entreprises, offres, candidatures, dossiers de stage.
- Stage: création après acceptation, informations étudiant, encadrant, validation direction, soutenance et décision finale via API; écrans étudiant/entreprise/admin ajoutés.

## 5. Preuves d’exécution

- `./gradlew clean test`: succès.
- `./gradlew build`: succès.
- `npm run build`: succès.
- `npm test -- --watch=false`: succès, 2 tests Angular.

## 6. Limites encore à valider humainement

- Aucun test E2E navigateur complet avec PostgreSQL réel n’a été exécuté.
- Aucun serveur SMTP réel n’a été utilisé; l’échec SMTP est testé avec un service simulé/défensif.
- Le responsive graphique n’a pas été vérifié visuellement sur tous les terminaux.
- Le diagramme UML original ne peut pas être confirmé; il n’était pas présent dans le dépôt.
