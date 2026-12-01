# Modèle de classes de référence STAGIA

## Constats de conception

Aucun diagramme UML original (`.puml`, `.drawio`, `.mmd`, image ou PDF) n’est présent dans le dépôt. Le modèle ci-dessous est dérivé des entités JPA, des spécifications documentées et des parcours métier demandés. Il ne remplace pas un diagramme validé métier; toute entité inexistante ou relation ambiguë doit rester expliquée dans l’audit.

```mermaid
classDiagram
    class AppUser {
        Long id
        String fullName
        String email
        String passwordHash
        Role role
        boolean enabled
        boolean emailVerified
        LocalDateTime createdAt
    }

    class Student {
        Long id
        String university
        String specialization
        String studyLevel
        String phone
        String cvUrl
        String linkedinUrl
        String githubUrl
    }

    class Company {
        Long id
        String companyName
        String industry
        String description
        String website
        String address
        String phone
        String logoUrl
        boolean verified
    }

    class InternshipOffer {
        Long id
        String title
        String description
        String domain
        String location
        String internshipType
        String duration
        LocalDate startDate
        LocalDate applicationDeadline
        String requiredSkills
        boolean published
    }

    class InternshipApplication {
        Long id
        String coverLetter
        String cvUrl
        ApplicationStatus status
        LocalDateTime appliedAt
        LocalDateTime updatedAt
    }

    class InternshipRecord {
        Long id
        StageStatus status
        String studentInformation
        String academicSupervisor
        String directorValidation
        String juryPresident
        String juryReporter
        LocalDate defenseDate
        String defenseLocation
        String finalDecision
    }

    class Notification {
        Long id
        String type
        String message
        String resourceUrl
        boolean read
        LocalDateTime createdAt
    }

    class EmailOtp {
        Long id
        String codeHash
        LocalDateTime createdAt
        LocalDateTime expiresAt
        LocalDateTime resendAvailableAt
        int attempts
        boolean used
    }

    AppUser "1" -- "0..1" Student : profile
    AppUser "1" -- "0..1" Company : profile
    AppUser "1" -- "0..*" Notification : receives
    AppUser "1" -- "0..1" EmailOtp : verification
    Company "1" -- "0..*" InternshipOffer : publishes
    Student "1" -- "0..*" InternshipApplication : submits
    InternshipOffer "1" -- "0..*" InternshipApplication : receives
    InternshipApplication "1" -- "0..1" InternshipRecord : becomes
```

## Cardinalités actives

- `AppUser` est la racine d’authentification et porte le rôle.
- `Student` est une extension 0..1 créée à l’inscription étudiant.
- `Company` est une extension 0..1 créée à l’inscription entreprise.
- Une candidature est unique pour le couple `(student, offer)`.
- Un dossier de stage est unique pour une candidature, créé uniquement après acceptation.
- Les notifications appartiennent à un utilisateur.
- Le code OTP actif appartient à un seul utilisateur.

## Écarts de modélisation déjà connus

- Aucun encadrant pédagogique n’est une entité dédiée: le champ texte `academicSupervisor` ne représente pas encore une relation utilisateur normalisée.
- Le jury président/rapporteur sont des champs texte; aucune entité membre de jury dédiée n’est définie.
- Aucun type dédié n’existe pour les documents: les chemins UUID persistés dans les champs de profil/candidature jouent ce rôle sans métadonnées centralisées.
- `ApplicationStatus` existe deux fois, dont une énumération dupliquée dans `entity.ApplicationStatus` sans utilisation connue.
- Aucun diagramme original ne permettait de valider les cardinalités ci-dessus comme référence historique.
