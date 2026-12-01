package tn.gestionstages.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.InternshipRecord;

public interface InternshipRecordRepository extends JpaRepository<InternshipRecord, Long> {
    Optional<InternshipRecord> findByApplicationId(Long applicationId);
    Optional<InternshipRecord> findByApplicationStudentUserId(Long userId);
    List<InternshipRecord> findByApplicationOfferCompanyUserId(Long userId);
}
