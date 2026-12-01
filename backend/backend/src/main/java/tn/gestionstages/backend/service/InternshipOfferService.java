package tn.gestionstages.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import tn.gestionstages.backend.dto.InternshipOfferRequest;
import tn.gestionstages.backend.entity.Company;
import tn.gestionstages.backend.entity.InternshipOffer;
import tn.gestionstages.backend.repository.CompanyRepository;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipOfferRepository;

@Service
@Transactional
public class InternshipOfferService {

    private final InternshipOfferRepository offerRepository;
    private final CompanyRepository companyRepository;
    private final InternshipApplicationRepository applicationRepository;

    public InternshipOfferService(
            InternshipOfferRepository offerRepository,
            CompanyRepository companyRepository,
            InternshipApplicationRepository applicationRepository) {
        this.offerRepository = offerRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
    }

    // Retrieve the company associated with the authenticated user
    private Company getCompany(Long userId) {
        return companyRepository.findByUserId(userId)
                .orElseThrow(()
                        -> new EntityNotFoundException("Company profile not found"));
    }

    // Create an internship offer
    public InternshipOffer createOffer(
            Long userId,
            InternshipOfferRequest request) {

        Company company = getCompany(userId);

        InternshipOffer offer = new InternshipOffer();

        offer.setCompany(company);
        updateOfferFields(offer, request);

        return offerRepository.save(offer);
    }

    // Get all published offers
    @Transactional(readOnly = true)
    public List<InternshipOffer> getPublishedOffers() {
        LocalDate today = LocalDate.now();
        return offerRepository.findByPublishedTrue().stream()
                .filter(offer -> offer.getApplicationDeadline() == null
                        || !offer.getApplicationDeadline().isBefore(today))
                .toList();
    }

    // Get all offers belonging to the authenticated company
    @Transactional(readOnly = true)
    public List<InternshipOffer> getCompanyOffers(Long userId) {
        return offerRepository.findByCompanyUserId(userId);
    }

    // Get one offer belonging to the authenticated company
    @Transactional(readOnly = true)
    public InternshipOffer getCompanyOffer(Long offerId, Long userId) {
        return findOwnedOffer(offerId, userId);
    }

    // Update an existing offer
    public InternshipOffer updateOffer(
            Long offerId,
            Long userId,
            InternshipOfferRequest request) {

        InternshipOffer offer = findOwnedOffer(offerId, userId);

        updateOfferFields(offer, request);

        return offerRepository.save(offer);
    }

    // Publish or unpublish an offer
    public InternshipOffer setPublished(
            Long offerId,
            Long userId,
            boolean published) {

        InternshipOffer offer = findOwnedOffer(offerId, userId);
        if (published && offer.getApplicationDeadline() != null
                && offer.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Cannot publish an offer whose application deadline has passed");
        }
        offer.setPublished(published);

        return offerRepository.save(offer);
    }

    // Delete an offer
    public void deleteOffer(Long offerId, Long userId) {

        InternshipOffer offer = findOwnedOffer(offerId, userId);
        if (applicationRepository.existsByOfferId(offerId)) {
            throw new IllegalStateException("Impossible de supprimer une offre ayant des candidatures");
        }

        offerRepository.delete(offer);
    }

    // Verify ownership before allowing any modification
    private InternshipOffer findOwnedOffer(Long offerId, Long userId) {

        InternshipOffer offer = offerRepository.findById(offerId)
                .orElseThrow(()
                        -> new EntityNotFoundException("Internship offer not found"));

        if (!offer.getCompany().getUser().getId().equals(userId)) {
            throw new AccessDeniedException(
                    "You are not allowed to manage this offer");
        }

        return offer;
    }

    // Map request fields to the entity
    private void updateOfferFields(
            InternshipOffer offer,
            InternshipOfferRequest request) {

        if (request.applicationDeadline() != null
                && request.applicationDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Application deadline cannot be in the past");
        }
        if (request.startDate() != null
                && request.applicationDeadline() != null
                && request.applicationDeadline().isAfter(request.startDate())) {
            throw new IllegalArgumentException("Application deadline must be before the start date");
        }
        offer.setTitle(request.title());
        offer.setDescription(request.description());
        offer.setDomain(request.domain());
        offer.setLocation(request.location());
        offer.setInternshipType(request.internshipType());
        offer.setDuration(request.duration());
        offer.setStartDate(request.startDate());
        offer.setApplicationDeadline(request.applicationDeadline());
        offer.setRequiredSkills(request.requiredSkills());
    }

    @Transactional(readOnly = true)
    public InternshipOffer getPublishedOffer(Long offerId) {
        InternshipOffer offer = offerRepository.findById(offerId)
                .orElseThrow(()
                        -> new EntityNotFoundException("Internship offer not found"));
        if (!offer.isPublished()) {
            throw new EntityNotFoundException("Internship offer not found");
        }
        if (offer.getApplicationDeadline() != null
                && offer.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new EntityNotFoundException("Internship offer not found");
        }
        return offer;
    }

    // Get all published offers with pagination
    @Transactional(readOnly = true)
    public Page<InternshipOffer> getPublishedOffers(Pageable pageable) {
        LocalDate today = LocalDate.now();
        List<InternshipOffer> allOffers = offerRepository.findByPublishedTrue().stream()
                .filter(offer -> offer.getApplicationDeadline() == null
                        || !offer.getApplicationDeadline().isBefore(today))
                .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allOffers.size());
        List<InternshipOffer> offersSubList =
                start >= allOffers.size() ? List.of() : allOffers.subList(start, end);
        return new PageImpl<>(offersSubList, pageable, allOffers.size());
    }

    // Search and paginate published offers
    @Transactional(readOnly = true)
    public Page<InternshipOffer> searchPublishedOffers(
            String keyword,
            String company,
            String location,
            String internshipType,
            String domain,
            String duration,
            String sort,
            Pageable pageable) {

        LocalDate today = LocalDate.now();
        java.util.stream.Stream<InternshipOffer> stream =
                offerRepository.findByPublishedTrue().stream()
                        .filter(offer -> offer.getApplicationDeadline() == null
                                || !offer.getApplicationDeadline().isBefore(today));

        if (keyword != null && !keyword.isBlank()) {
            String value = keyword.toLowerCase();
            stream = stream.filter(offer ->
                    offer.getTitle().toLowerCase().contains(value)
                    || offer.getDescription().toLowerCase().contains(value)
                    || (offer.getRequiredSkills() != null
                        && offer.getRequiredSkills().toLowerCase().contains(value)));
        }
        if (company != null && !company.isBlank()) {
            stream = stream.filter(offer -> offer.getCompany().getCompanyName()
                    .toLowerCase().contains(company.toLowerCase()));
        }
        if (location != null && !location.isBlank()) {
            stream = stream.filter(offer -> offer.getLocation() != null
                    && offer.getLocation().toLowerCase().contains(location.toLowerCase()));
        }
        if (internshipType != null && !internshipType.isBlank()) {
            stream = stream.filter(offer -> offer.getInternshipType() != null
                    && offer.getInternshipType().equalsIgnoreCase(internshipType));
        }
        if (domain != null && !domain.isBlank()) {
            stream = stream.filter(offer -> offer.getDomain() != null
                    && offer.getDomain().equalsIgnoreCase(domain));
        }
        if (duration != null && !duration.isBlank()) {
            stream = stream.filter(offer -> offer.getDuration() != null
                    && offer.getDuration().toLowerCase().contains(duration.toLowerCase()));
        }

        java.util.List<InternshipOffer> filtered = stream.toList();
        java.util.Comparator<InternshipOffer> comparator;
        if ("title".equalsIgnoreCase(sort)) {
            comparator = java.util.Comparator.comparing(InternshipOffer::getTitle,
                    java.util.Comparator.nullsLast(String::compareToIgnoreCase));
        } else {
            comparator = java.util.Comparator.comparing(InternshipOffer::getCreatedAt,
                    java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()));
        }
        filtered = filtered.stream().sorted(comparator).toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        java.util.List<InternshipOffer> pageContent =
                start >= filtered.size() ? java.util.List.of() : filtered.subList(start, end);
        return new PageImpl<>(pageContent, pageable, filtered.size());
    }
}
