package tn.gestionstages.backend.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.InternshipOffer;

public interface InternshipOfferRepository
        extends JpaRepository<InternshipOffer, Long> {

    List<InternshipOffer> findByCompanyId(Long companyId);

    List<InternshipOffer> findByCompanyUserId(Long userId);

    List<InternshipOffer> findByPublishedTrue();

    Page<InternshipOffer> findByPublishedTrue(Pageable pageable);

    long countByCompanyUserId(Long userId);

    long countByCompanyUserIdAndPublishedTrue(Long userId);
}
