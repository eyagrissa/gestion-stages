# Audit authentification JWT + OTP STAGIA

Date: 1 décembre 2026.

## Fonctionnement constaté

- `POST /api/auth/register` crée immédiatement un utilisateur, un profil étudiant ou entreprise et active le compte sans vérification email.
- L’email est normalisé en minuscules; l’unicité existe en base et est vérifiée avant création.
- Le mot de passe est haché avec `PasswordEncoder`/BCrypt.
- `POST /api/auth/login` vérifie uniquement l’activation et le mot de passe.
- Aucun compte `emailVerified` n’existait auparavant.
- JWT signé HMAC contient l’email et le rôle.
- Le filtre JWT vérifie la signature, l’email, l’activation et le rôle via Spring Security.
- Angular conserve le JWT et les données utilisateur dans `sessionStorage`, puis garde la session au rechargement.
- Les redirections sont basées sur `response.role` côté login et les routes sont gardées par rôle.

## Causes et risques identifiés

1. Toute inscription pouvait se connecter immédiatement sans preuve de possession de l’adresse email.
2. Aucun code OTP, expiration, tentatives, usage unique ou empreinte n’existait.
3. `EmailService` acceptait silencieusement l’absence/échec SMTP et ne distinguait pas l’échec d’un envoi réussi.
4. Le filtre JWT ne vérifiait pas `emailVerified`.
5. L’API d’inscription pouvait renvoyer l’utilisateur comme créé sans processus de vérification.
6. Les propriétés mail utilisaient les noms internes `SPRING_MAIL_*`, sans correspondance demandée aux variables `MAIL_*`.
7. Les comptes historiques n’ont pas de modèle de migration clair pour l’activation email.

## Décision de compatibilité historique

- Le nouveau champ `emailVerified` sera ajouté sans supprimer les comptes.
- Migration additive: les lignes existantes seront marquées vérifiées afin d’éviter de déconnecter les comptes déjà opérationnels.
- Les nouveaux comptes seront créés `emailVerified=false`.
- Cette stratégie ne déclare pas arbitrairement les futures inscriptions vérifiées.
- Les entreprises restent indépendantes: `emailVerified` autorise la connexion; `Company.verified` reste géré par l’administrateur.

## Implémentation vérifiée

- `AppUser.emailVerified` ajouté.
- Entité `EmailOtp` avec empreinte HMAC-SHA256, expiration, renvoi, tentatives et usage unique.
- Migration additive `V3__email_verification_otp.sql`.
- Endpoints `/api/auth/verify-email`, `/resend-otp`, `/verification-status` ajoutés.
- Inscription: compte créé non vérifié puis OTP envoyé avant succès HTTP.
- Connexion: refuse les comptes non vérifiés et désactivés.
- Filtre JWT: refuse désormais les utilisateurs non vérifiés.
- SMTP: variables `MAIL_*` uniquement; absence/échec explicite pour les OTP.
- Angular: redirection inscription vers `/verify-email`, saisie/presse-papier, compteur et renvoi.

## Tests exécutés

- `./gradlew clean test`: succès.
- Tests unitaires: inscription STUDENT/COMPANY, connexion non vérifiée/vérifiée, suspension, OTP valide/réutilisé/expiré, tentatives, renvoi rapide et échec SMTP.

## Audit de sécurité OTP — 1 décembre 2026

### Problèmes réels corrigés
- Suppression du secret OTP par défaut; `APP_OTP_SECRET` est maintenant obligatoire.
- Refus de démarrage si le secret est absent, inférieur à 32 octets ou manifeste faible.
- Secret JWT sans valeur par défaut; `APP_JWT_SECRET` validé au démarrage.
- Incrémentation OTP déplacée dans `OtpAttemptService` avec transaction `REQUIRES_NEW` et verrou pessimiste.
- Chaque tentative est persistée avec `saveAndFlush`; la cinquième tente verrouille le code avec `used=true`.
- Vérification correcte des codes utilisé, expiré, bloqué, déjà vérifié et sans code actif.
- Envoi SMTP effectué avant remplacement du code: un échec SMTP ne laisse pas un nouveau code inutilisable et ne remplace pas l’ancien code.
- Approbation entreprise conservée indépendamment de `emailVerified`.
- `ddl-auto` final positionné sur `validate`; Flyway reste géré pour les évolutions de schéma.

### Preuves exécutées
- `./gradlew clean test`: succès, 16 tests exécutés.
- Test JPA réel `OtpAttemptTransactionTests`: cinq tentatives, persistance, blocage, code expiré et vérification valide.
- Test JWT: compte non vérifié rejeté avec HTTP 401.
- Test entreprise: email vérifié mais entreprise non approuvée reste bloquée.
- Secret OTP absent/faible testé.
- Échec SMTP testé comme exception HTTP explicite.
- `./gradlew build`: succès.
- `npm run build`: succès, quatre avertissements CSS de budget uniquement.
