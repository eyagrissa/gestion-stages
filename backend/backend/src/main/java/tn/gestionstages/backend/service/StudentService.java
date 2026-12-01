package tn.gestionstages.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.gestionstages.backend.dto.InternshipOfferResponse;
import tn.gestionstages.backend.dto.NotificationResponse;
import tn.gestionstages.backend.dto.StudentDashboardResponse;
import tn.gestionstages.backend.dto.StudentProfileRequest;
import tn.gestionstages.backend.dto.StudentProfileResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Student;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipOfferRepository;
import tn.gestionstages.backend.repository.NotificationRepository;
import tn.gestionstages.backend.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final InternshipOfferRepository offerRepository;
    private final NotificationRepository notificationRepository;
    private final DocumentService documentService;

    public StudentService(StudentRepository studentRepository,
                          InternshipApplicationRepository applicationRepository,
                          InternshipOfferRepository offerRepository,
                          NotificationRepository notificationRepository,
                          DocumentService documentService) {
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.offerRepository = offerRepository;
        this.notificationRepository = notificationRepository;
        this.documentService = documentService;
    }

    private Student getStudent(AppUser user) {

        if (user.getRole() != Role.STUDENT) {
            throw new AccessDeniedException(
                "Accès réservé aux étudiants"
            );
        }

        return studentRepository.findByUserId(user.getId())
            .orElseGet(() -> {
                Student student = new Student();
                student.setUser(user);
                return studentRepository.save(student);
            });
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(AppUser user) {

        return toResponse(getStudent(user));
    }

    @Transactional
    public StudentProfileResponse updateProfile(
        AppUser user,
        StudentProfileRequest request
    ) {

        Student student = getStudent(user);

        // A profile can reference only a CV owned by its authenticated student.
        documentService.validateStudentCv(user.getId(), request.cvUrl());

        student.setUniversity(request.university());
        student.setSpecialization(request.specialization());
        student.setStudyLevel(request.studyLevel());
        student.setPhone(request.phone());
        student.setCvUrl(request.cvUrl());
        student.setLinkedinUrl(request.linkedinUrl());
        student.setGithubUrl(request.githubUrl());

        return toResponse(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboard(AppUser user) {
        Student student = getStudent(user);
        LocalDate today = LocalDate.now();
        List<InternshipOfferResponse> recentOffers = offerRepository.findByPublishedTrue().stream()
            .filter(offer -> offer.getApplicationDeadline() == null || !offer.getApplicationDeadline().isBefore(today))
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(5)
            .map(InternshipOfferResponse::from)
            .toList();
        List<NotificationResponse> notifications = notificationRepository
            .findByUserIdOrderByCreatedAtDesc(user.getId()).stream().limit(5)
            .map(NotificationResponse::from).toList();

        return new StudentDashboardResponse(
            applicationRepository.countByStudentId(student.getId()),
            applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.PENDING),
            applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.ACCEPTED),
            applicationRepository.countByStudentIdAndStatus(student.getId(), ApplicationStatus.REJECTED),
            recentOffers,
            notifications);
    }

    private StudentProfileResponse toResponse(Student student) {

        AppUser user = student.getUser();

        return new StudentProfileResponse(
            student.getId(),
            user.getFullName(),
            user.getEmail(),
            student.getUniversity(),
            student.getSpecialization(),
            student.getStudyLevel(),
            student.getPhone(),
            student.getCvUrl(),
            student.getLinkedinUrl(),
            student.getGithubUrl()
        );
    }
}
