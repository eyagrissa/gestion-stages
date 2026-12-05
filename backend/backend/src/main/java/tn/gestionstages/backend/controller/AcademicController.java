package tn.gestionstages.backend.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.InternshipRecord;
import tn.gestionstages.backend.entity.Student;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.repository.CompanyRepository;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipOfferRepository;
import tn.gestionstages.backend.repository.InternshipRecordRepository;
import tn.gestionstages.backend.repository.StudentRepository;

@RestController
@RequestMapping("/api/academic")
public class AcademicController {

    private final StudentRepository students;
    private final CompanyRepository companies;
    private final InternshipOfferRepository offers;
    private final InternshipApplicationRepository applications;
    private final InternshipRecordRepository records;

    public AcademicController(StudentRepository students,
                              CompanyRepository companies,
                              InternshipOfferRepository offers,
                              InternshipApplicationRepository applications,
                              InternshipRecordRepository records) {
        this.students = students;
        this.companies = companies;
        this.offers = offers;
        this.applications = applications;
        this.records = records;
    }

    public record StudentWithoutStage(Long id, String fullName, String email, String university, String specialization, String studyLevel, long applicationsCount) {}
    public record SupervisorLoad(String supervisor, long count) {}
    public record CompanySummary(Long id, String companyName, String industry, String address, boolean verified) {}
    public record AcademicOverview(
            long totalStudents,
            long studentsWithStage,
            long studentsWithoutStageCount,
            long totalOffers,
            long totalApplications,
            long totalCompanies,
            long verifiedCompanies,
            List<StudentWithoutStage> studentsWithoutStage,
            List<SupervisorLoad> supervisorLoads,
            List<CompanySummary> companies
    ) {}

    @GetMapping("/overview")
    public AcademicOverview overview(@AuthenticationPrincipal AppUser user) {
        List<Student> allStudents = students.findAll();
        List<InternshipRecord> allRecords = records.findAll();
        Set<Long> placedStudentIds = allRecords.stream()
                .map(r -> r.getApplication().getStudent().getId())
                .collect(Collectors.toSet());

        List<StudentWithoutStage> withoutStage = allStudents.stream()
                .filter(s -> !placedStudentIds.contains(s.getId()))
                .map(s -> new StudentWithoutStage(
                        s.getId(),
                        s.getUser().getFullName(),
                        s.getUser().getEmail(),
                        s.getUniversity(),
                        s.getSpecialization(),
                        s.getStudyLevel(),
                        applications.findByStudentId(s.getId()).size()))
                .toList();

        Map<String, Long> loadMap = allRecords.stream()
                .filter(r -> r.getAcademicSupervisor() != null && !r.getAcademicSupervisor().isBlank())
                .collect(Collectors.groupingBy(InternshipRecord::getAcademicSupervisor, Collectors.counting()));

        List<SupervisorLoad> loads = loadMap.entrySet().stream()
                .map(e -> new SupervisorLoad(e.getKey(), e.getValue()))
                .toList();

        var allCompanies = companies.findAll();
        List<CompanySummary> companyList = allCompanies.stream()
                .map(c -> new CompanySummary(c.getId(), c.getCompanyName(), c.getIndustry(), c.getAddress(), c.isVerified()))
                .toList();

        long verifiedCount = allCompanies.stream().filter(c -> c.isVerified()).count();

        return new AcademicOverview(
                allStudents.size(),
                placedStudentIds.size(),
                withoutStage.size(),
                offers.count(),
                applications.count(),
                allCompanies.size(),
                verifiedCount,
                withoutStage,
                loads,
                companyList
        );
    }
}
