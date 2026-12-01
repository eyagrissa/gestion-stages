package tn.gestionstages.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.InternshipApplication;
import tn.gestionstages.backend.enums.ApplicationStatus;

public interface InternshipApplicationRepository
        extends JpaRepository<InternshipApplication, Long> {

    List<InternshipApplication> findByStudentId(Long studentId);

    List<InternshipApplication> findByOfferId(Long offerId);

    List<InternshipApplication> findByStatus(ApplicationStatus status);

    boolean existsByStudentIdAndOfferId(Long studentId, Long offerId);

    boolean existsByOfferId(Long offerId);

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, ApplicationStatus status);

    long countByOfferCompanyId(Long companyId);

    long countByOfferCompanyIdAndStatus(Long companyId, ApplicationStatus status);

    List<InternshipApplication> findByOfferCompanyUserId(Long userId);

    boolean existsByCvUrlAndOfferCompanyUserId(String cvUrl, Long userId);





}
