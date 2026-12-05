package tn.gestionstages.backend.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Company;
import tn.gestionstages.backend.entity.InternshipApplication;
import tn.gestionstages.backend.entity.InternshipOffer;
import tn.gestionstages.backend.entity.InternshipRecord;
import tn.gestionstages.backend.entity.Notification;
import tn.gestionstages.backend.entity.StageStatus;
import tn.gestionstages.backend.entity.Student;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.CompanyRepository;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipOfferRepository;
import tn.gestionstages.backend.repository.InternshipRecordRepository;
import tn.gestionstages.backend.repository.NotificationRepository;
import tn.gestionstages.backend.repository.StudentRepository;
import tn.gestionstages.backend.repository.UserRepository;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final StudentRepository students;
    private final CompanyRepository companies;
    private final InternshipOfferRepository offers;
    private final InternshipApplicationRepository applications;
    private final InternshipRecordRepository records;
    private final NotificationRepository notifications;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository users,
            StudentRepository students,
            CompanyRepository companies,
            InternshipOfferRepository offers,
            InternshipApplicationRepository applications,
            InternshipRecordRepository records,
            NotificationRepository notifications,
            PasswordEncoder passwordEncoder) {
        this.users = users;
        this.students = students;
        this.companies = companies;
        this.offers = offers;
        this.applications = applications;
        this.records = records;
        this.notifications = notifications;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        String defaultHash = passwordEncoder.encode("StageFlow2026!");
        seedTunisianPartnerOffers(defaultHash);
        refreshOfferFreshness();
        if (offers.count() > 0 && companies.findAll().stream().anyMatch(c -> "NovaTech Tunisie".equals(c.getCompanyName()))) {
            return;
        }

        // Academic & Admin users
        createUserIfMissing("Amine Khelifi", "admin@stageflow.tn", Role.ADMIN, defaultHash);
        createUserIfMissing("Pr. Nadia Bouazizi", "chef.dept@stageflow.tn", Role.DEPARTMENT_HEAD, defaultHash);
        createUserIfMissing("Mme. Salma Gharbi", "secretaire@stageflow.tn", Role.SECRETARY, defaultHash);
        createUserIfMissing("Dr. Hatem Jaziri", "directeur@stageflow.tn", Role.DIRECTOR, defaultHash);
        createUserIfMissing("Dr. Mehdi Ayari", "enseignant@stageflow.tn", Role.SUPERVISOR, defaultHash);

        // Students
        Student yasmine = createStudentIfMissing(
                "Yasmine Ben Ali", "etudiant@stageflow.tn", defaultHash,
                "INSAT Tunis", "Génie Logiciel & Cloud", "M2", "+216 22 410 890");
        Student karim = createStudentIfMissing(
                "Karim Mansour", "karim.mansour@stageflow.tn", defaultHash,
                "ENSI Manouba", "Data Science & IA", "M2", "+216 55 312 440");
        Student sarra = createStudentIfMissing(
                "Sarra Trabelsi", "sarra.trabelsi@stageflow.tn", defaultHash,
                "ESPRIT Tunis", "Cybersécurité", "L3", "+216 98 701 234");

        // Companies
        Company novatech = createCompanyIfMissing(
                "Sami Ben Amor", "entreprise@stageflow.tn", defaultHash,
                "NovaTech Tunisie", "Développement Logiciel & Cloud",
                "Éditeur de solutions SaaS cloud-native et microservices.",
                "https://novatech.tn", "Lac 2, Tunis", "+216 71 900 111", true);

        Company horizon = createCompanyIfMissing(
                "Lina Chaabane", "horizon@stageflow.tn", defaultHash,
                "Horizon Cloud & IA", "Intelligence Artificielle & Data",
                "Cabinet d’ingénierie Data, MLOps et analytique temps réel.",
                "https://horizon-ia.tn", "Pôle Technologique, Sousse", "+216 73 410 220", true);

        createCompanyIfMissing(
                "Rami Boulares", "startup@stageflow.tn", defaultHash,
                "PixelLab Studio", "Design & Produit Numérique",
                "Studio produit spécialisé en interfaces interactives.",
                "https://pixellab.tn", "Centre Urbain Nord, Tunis", "+216 71 220 330", false);

        // Published Offers
        LocalDate today = LocalDate.now();
        InternshipOffer o1 = createOffer(novatech, "Développeur Full Stack Angular / Spring Boot",
                "Participez à la conception d’une plateforme SaaS universitaire avec API REST sécurisées et interface réactive.",
                "Développement Web", "Tunis · Lac 2", "PFE", "6 mois",
                today.plusDays(20), today.plusDays(45), "Angular, TypeScript, Spring Boot, PostgreSQL", true);

        InternshipOffer o2 = createOffer(horizon, "Ingénieur Data & Machine Learning",
                "Construisez des pipelines ETL, modèles prédictifs et tableaux de bord analytiques en production.",
                "Data & IA", "Sousse · Technopole", "PFE", "6 mois",
                today.plusDays(25), today.plusDays(50), "Python, PyTorch, SQL, Docker", true);

        InternshipOffer o3 = createOffer(novatech, "Ingénieur DevOps & Kubernetes",
                "Automatisez les déploiements CI/CD, l’observabilité et la sécurité des clusters cloud.",
                "Cloud & DevOps", "Télétravail / Tunis", "Stage d'été", "3 mois",
                today.plusDays(30), today.plusDays(60), "Docker, Kubernetes, GitHub Actions, Terraform", true);

        InternshipOffer o4 = createOffer(horizon, "Analyste Cybersécurité SOC",
                "Audit applicatif, détection d’anomalies et durcissement d’infrastructures web.",
                "Cybersécurité", "Ariana · El Ghazala", "PFE", "5 mois",
                today.plusDays(15), today.plusDays(35), "OWASP, Linux, SIEM, Réseaux", true);

        InternshipOffer o5 = createOffer(novatech, "Product Designer UI/UX",
                "Concevez des parcours fluides, design systems accessibles et prototypes interactifs.",
                "Design & Produit", "Tunis · Centre Urbain", "Stage perfectionnement", "4 mois",
                today.plusDays(18), today.plusDays(40), "Figma, Design System, Accessibilité, Prototypage", true);

        InternshipOffer o6 = createOffer(horizon, "Développeur Mobile Flutter",
                "Développez une application mobile multiplateforme connectée en temps réel.",
                "Mobile", "Sfax · Centre", "PFE", "6 mois",
                today.plusDays(28), today.plusDays(55), "Flutter, Dart, REST API, Firebase", true);

        InternshipOffer o7 = createOffer(novatech, "Consultant BI & Power BI",
                "Modélisation décisionnelle et création de rapports exécutifs interactifs.",
                "Business Intelligence", "Tunis · Lac 1", "Stage d'été", "3 mois",
                today.plusDays(22), today.plusDays(42), "Power BI, DAX, SQL Server, ETL", true);

        createOffer(novatech, "Architecte Microservices Java (Brouillon)",
                "Offre en cours de préparation par l’équipe technique.",
                "Architecture Logicielle", "Tunis", "PFE", "6 mois",
                today.plusDays(40), today.plusDays(70), "Java 21, Kafka, Spring Cloud", false);

        // Applications & Internship Records across pedagogical stages
        InternshipApplication a1 = createApp(yasmine, o1, ApplicationStatus.ACCEPTED,
                "Passionnée par Angular et Spring Boot, je souhaite réaliser mon PFE au sein de NovaTech.");
        InternshipApplication a2 = createApp(yasmine, o3, ApplicationStatus.REVIEWING,
                "Expérience en CI/CD GitHub Actions et conteneurisation Docker.");
        InternshipApplication a3 = createApp(yasmine, o5, ApplicationStatus.PENDING,
                "Sensible à l’ergonomie et aux design systems modernes.");

        InternshipApplication a4 = createApp(karim, o2, ApplicationStatus.ACCEPTED,
                "Projet académique avancé en NLP et pipelines Python.");
        InternshipApplication a5 = createApp(karim, o7, ApplicationStatus.REJECTED,
                "Candidature orientée BI.");

        InternshipApplication a6 = createApp(sarra, o4, ApplicationStatus.ACCEPTED,
                "Certification sécurité applicative et audit OWASP.");

        // Pedagogical Internship Records
        InternshipRecord r1 = new InternshipRecord();
        r1.setApplication(a1);
        r1.setStatus(StageStatus.DEFENSE_SCHEDULED);
        r1.setStudentInformation("Sujet : Plateforme StageFlow · Tuteur entreprise : Sami Ben Amor · Du 01/02 au 31/07.");
        r1.setAcademicSupervisor("Dr. Mehdi Ayari");
        r1.setDirectorValidation("Validé");
        r1.setJuryPresident("Pr. Nadia Bouazizi");
        r1.setJuryReporter("Dr. Mehdi Ayari");
        r1.setDefenseDate(today.plusDays(14));
        r1.setDefenseLocation("Amphi A · Pôle Technologique");
        records.save(r1);

        InternshipRecord r2 = new InternshipRecord();
        r2.setApplication(a4);
        r2.setStatus(StageStatus.SUPERVISOR_ASSIGNED);
        r2.setStudentInformation("Sujet : Pipeline MLOps temps réel · Tuteur entreprise : Lina Chaabane.");
        r2.setAcademicSupervisor("Dr. Mehdi Ayari");
        records.save(r2);

        InternshipRecord r3 = new InternshipRecord();
        r3.setApplication(a6);
        r3.setStatus(StageStatus.INFORMATION_COMPLETED);
        r3.setStudentInformation("Sujet : Audit SOC & Durcissement · Tuteur entreprise : Karim Gharbi.");
        records.save(r3);

        // Notifications for demo student & companies
        createNotif(yasmine.getUser(), "DEFENSE_SCHEDULED",
                "Votre soutenance pour « Développeur Full Stack Angular / Spring Boot » est planifiée.", "/student/internship", false);
        createNotif(yasmine.getUser(), "APPLICATION_ACCEPTED",
                "Félicitations ! NovaTech Tunisie a accepté votre candidature.", "/student/applications", false);
        createNotif(novatech.getUser(), "APPLICATION_RECEIVED",
                "Nouvelle candidature de Yasmine Ben Ali pour Développeur Full Stack.", "/company/applications", false);
        createNotif(horizon.getUser(), "STAGE_INFORMATION",
                "Karim Mansour a complété les informations de son dossier de stage.", "/company/internships", false);

        // If the user already registered eyajo5297@gmail.com, enrich her space too
        users.findByEmail("eyajo5297@gmail.com").ifPresent(eyaUser -> {
            students.findByUserId(eyaUser.getId()).ifPresent(eyaStudent -> {
                if (applications.findByStudentId(eyaStudent.getId()).isEmpty()) {
                    InternshipApplication eyaApp1 = createApp(eyaStudent, o1, ApplicationStatus.ACCEPTED,
                            "Motivée pour rejoindre NovaTech sur le projet Full Stack Angular / Spring Boot.");
                    createApp(eyaStudent, o2, ApplicationStatus.REVIEWING,
                            "Intéressée par l’ingénierie Data & Machine Learning.");
                    createApp(eyaStudent, o5, ApplicationStatus.PENDING,
                            "Candidature pour le poste Product Designer UI/UX.");

                    InternshipRecord eyaRecord = new InternshipRecord();
                    eyaRecord.setApplication(eyaApp1);
                    eyaRecord.setStatus(StageStatus.SUPERVISOR_ASSIGNED);
                    eyaRecord.setStudentInformation("Sujet : Développement d’une plateforme de suivi des stages · Tuteur : Sami Ben Amor.");
                    eyaRecord.setAcademicSupervisor("Dr. Mehdi Ayari");
                    records.save(eyaRecord);

                    createNotif(eyaUser, "WELCOME_STAGEFLOW",
                            "Bienvenue sur StageFlow ! Votre candidature chez NovaTech Tunisie a été acceptée.", "/student/applications", false);
                    createNotif(eyaUser, "SUPERVISOR_ASSIGNED",
                            "Dr. Mehdi Ayari a été affecté comme votre encadrant universitaire.", "/student/internship", false);
                }
            });
        });

        List.of(o1, o2, o3, o4, o5, o6, o7);
    }

    private AppUser createUserIfMissing(String fullName, String email, Role role, String passwordHash) {
        return users.findByEmail(email).orElseGet(() -> {
            AppUser u = new AppUser();
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPasswordHash(passwordHash);
            u.setRole(role);
            u.setEnabled(true);
            u.setEmailVerified(true);
            return users.save(u);
        });
    }

    private Student createStudentIfMissing(String fullName, String email, String passwordHash,
                                           String university, String specialization, String level, String phone) {
        AppUser user = createUserIfMissing(fullName, email, Role.STUDENT, passwordHash);
        return students.findByUserId(user.getId()).orElseGet(() -> {
            Student s = new Student();
            s.setUser(user);
            s.setUniversity(university);
            s.setSpecialization(specialization);
            s.setStudyLevel(level);
            s.setPhone(phone);
            return students.save(s);
        });
    }

    private Company createCompanyIfMissing(String fullName, String email, String passwordHash,
                                           String companyName, String industry, String description,
                                           String website, String address, String phone, boolean verified) {
        AppUser user = createUserIfMissing(fullName, email, Role.COMPANY, passwordHash);
        return companies.findByUserId(user.getId()).orElseGet(() -> {
            Company c = new Company();
            c.setUser(user);
            c.setCompanyName(companyName);
            c.setIndustry(industry);
            c.setDescription(description);
            c.setWebsite(website);
            c.setAddress(address);
            c.setPhone(phone);
            c.setVerified(verified);
            return companies.save(c);
        });
    }

    private InternshipOffer createOffer(Company company, String title, String description,
                                        String domain, String location, String type, String duration,
                                        LocalDate startDate, LocalDate deadline, String skills, boolean published) {
        InternshipOffer offer = new InternshipOffer();
        offer.setCompany(company);
        offer.setTitle(title);
        offer.setDescription(description);
        offer.setDomain(domain);
        offer.setLocation(location);
        offer.setInternshipType(type);
        offer.setDuration(duration);
        offer.setStartDate(startDate);
        offer.setApplicationDeadline(deadline);
        offer.setRequiredSkills(skills);
        offer.setPublished(published);
        return offers.save(offer);
    }

    private InternshipApplication createApp(Student student, InternshipOffer offer,
                                            ApplicationStatus status, String coverLetter) {
        InternshipApplication app = new InternshipApplication();
        app.setStudent(student);
        app.setOffer(offer);
        app.setStatus(status);
        app.setCoverLetter(coverLetter);
        return applications.save(app);
    }

    private void createNotif(AppUser user, String type, String message, String url, boolean read) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setMessage(message);
        n.setResourceUrl(url);
        n.setRead(read);
        notifications.save(n);
    }

    private void seedTunisianPartnerOffers(String defaultHash) {
        if (companies.findAll().stream().anyMatch(c -> "InstaDeep Tunis".equals(c.getCompanyName()))) {
            return;
        }
        LocalDate base = LocalDate.now().plusMonths(2);
        Company instadeep = createCompanyIfMissing(
                "Karim Beguir Team", "recrutement@instadeep-demo.tn", defaultHash,
                "InstaDeep Tunis", "Intelligence Artificielle",
                "Leader africain de l’IA décisionnelle et du Deep Learning.",
                "https://instadeep.com", "Centre Urbain Nord, Tunis", "+216 71 800 100", true);
        Company vermeg = createCompanyIfMissing(
                "RH Vermeg", "careers@vermeg-demo.tn", defaultHash,
                "Vermeg Tunisie", "FinTech & Assurance",
                "Éditeur logiciel international spécialisé en finance et assurance.",
                "https://vermeg.com", "Lac 1, Tunis", "+216 71 160 600", true);
        Company proxym = createCompanyIfMissing(
                "Equipe Proxym", "stages@proxym-demo.tn", defaultHash,
                "Proxym Group Sousse", "Transformation Digitale",
                "ESN majeure basée au Pôle Technologique de Sousse.",
                "https://proxym-group.com", "Novation City, Sousse", "+216 73 368 000", true);
        Company expensya = createCompanyIfMissing(
                "Talent Expensya", "jobs@expensya-demo.tn", defaultHash,
                "Expensya by Medius", "SaaS & Automatisation",
                "Solution SaaS intelligente de gestion des dépenses professionnelles.",
                "https://expensya.com", "Technopole El Ghazala, Ariana", "+216 70 020 300", true);

        createOffer(instadeep, "PFE — Deep Learning & Computer Vision (Tunis)",
                "Développez des modèles de vision par ordinateur et pipelines GPU en production.",
                "Intelligence Artificielle", "Tunis · Centre Urbain Nord", "PFE", "6 mois",
                base, base.plusMonths(2), "Python, PyTorch, CUDA, Docker", true);
        createOffer(vermeg, "PFE — Développeur Java / Angular FinTech",
                "Conception de modules bancaires haute disponibilité avec Spring Boot et Angular.",
                "Développement Web", "Tunis · Lac 1", "PFE", "6 mois",
                base, base.plusMonths(2), "Java 21, Spring Boot, Angular, PostgreSQL", true);
        createOffer(proxym, "PFE — Ingénieur Cloud & DevOps (Novation City Sousse)",
                "Automatisation CI/CD, Kubernetes et observabilité pour clients européens.",
                "Cloud & DevOps", "Sousse · Novation City", "PFE", "6 mois",
                base.plusDays(5), base.plusMonths(2), "Kubernetes, Docker, Terraform, GitLab CI", true);
        createOffer(expensya, "PFE — OCR & Traitement Automatique de Documents",
                "Amélioration des modèles d’extraction intelligente de factures et reçus.",
                "Data & IA", "Ariana · El Ghazala", "PFE", "6 mois",
                base.plusDays(10), base.plusMonths(3), "Python, NLP, OCR, TypeScript", true);
    }

    /**
     * Keeps demo offers usable: pushes expired/near-expiry deadlines forward and attaches
     * a real, live source link (company careers page, Tanitjobs or LinkedIn search).
     */
    private void refreshOfferFreshness() {
        LocalDate today = LocalDate.now();
        for (InternshipOffer offer : offers.findAll()) {
            boolean changed = false;
            LocalDate deadline = offer.getApplicationDeadline();
            if (offer.isPublished() && (deadline == null || deadline.isBefore(today.plusDays(7)))) {
                long id = offer.getId() == null ? 0 : offer.getId();
                LocalDate newDeadline = today.plusDays(30 + (id * 7) % 45);
                offer.setApplicationDeadline(newDeadline);
                if (offer.getStartDate() == null || offer.getStartDate().isBefore(newDeadline)) {
                    offer.setStartDate(newDeadline.plusDays(20));
                }
                changed = true;
            }
            if (offer.getExternalUrl() == null || offer.getExternalUrl().isBlank()) {
                offer.setExternalUrl(sourceUrlFor(offer));
                changed = true;
            }
            if (changed) offers.save(offer);
        }
    }

    private String sourceUrlFor(InternshipOffer offer) {
        String company = offer.getCompany() == null ? "" : String.valueOf(offer.getCompany().getCompanyName());
        if (company.startsWith("InstaDeep")) return "https://www.instadeep.com/careers";
        if (company.startsWith("Vermeg")) return "https://www.vermeg.com/careers";
        if (company.startsWith("Proxym")) return "https://www.proxym-group.com";
        String q = java.net.URLEncoder.encode("stage " + (offer.getDomain() == null ? "" : offer.getDomain()),
                java.nio.charset.StandardCharsets.UTF_8);
        return "https://www.tanitjobs.com/jobs/?listing_type%5Bequal%5D=Job&keywords%5Ball_words%5D=" + q;
    }
}
