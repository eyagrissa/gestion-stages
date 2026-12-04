package tn.gestionstages.backend.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.InternshipOffer;

public interface InternshipOfferRepository
        extends JpaRepository<InternshipOffer, Long> {

    @EntityGraph(attributePaths = {"company", "company.user"})
    List<InternshipOffer> findByCompanyId(Long companyId);

    @EntityGraph(attributePaths = {"company", "company.user"})
    List<InternshipOffer> findByCompanyUserId(Long userId);

    @EntityGraph(attributePaths = {"company", "company.user"})
    List<InternshipOffer> findByPublishedTrue();

    @EntityGraph(attributePaths = {"company", "company.user"})
    Page<InternshipOffer> findByPublishedTrue(Pageable pageable);

    long countByCompanyUserId(Long userId);

    long countByCompanyUserIdAndPublishedTrue(Long userId);
}
