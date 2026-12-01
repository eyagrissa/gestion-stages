package tn.gestionstages.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.gestionstages.backend.dto.CompanyDashboardResponse;
import tn.gestionstages.backend.dto.CompanyProfileRequest;
import tn.gestionstages.backend.dto.CompanyProfileResponse;
import tn.gestionstages.backend.dto.NotificationResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Company;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.CompanyRepository;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipOfferRepository;
import tn.gestionstages.backend.repository.NotificationRepository;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipOfferRepository offerRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;

    public CompanyService(CompanyRepository companyRepository,
                          InternshipOfferRepository offerRepository,
                          InternshipApplicationRepository applicationRepository,
                          NotificationRepository notificationRepository) {
        this.companyRepository = companyRepository;
        this.offerRepository = offerRepository;
        this.applicationRepository = applicationRepository;
        this.notificationRepository = notificationRepository;
    }

    private Company getCompany(AppUser user) {

        if (user == null || user.getRole() != Role.COMPANY) {
            throw new AccessDeniedException(
                "Accès réservé aux entreprises"
            );
        }

        return companyRepository.findByUserId(user.getId())
            .orElseGet(() -> {
                Company company = new Company();
                company.setUser(user);
                company.setCompanyName(user.getFullName());
                return companyRepository.save(company);
            });
    }

    @Transactional(readOnly = true)
    public CompanyProfileResponse getProfile(AppUser user) {
        return toResponse(getCompany(user));
    }

    @Transactional
    public CompanyProfileResponse updateProfile(
        AppUser user,
        CompanyProfileRequest request
    ) {

        Company company = getCompany(user);

        if (request.companyName() != null
                && !request.companyName().isBlank()) {
            company.setCompanyName(request.companyName());
        }

        company.setIndustry(request.industry());
        company.setDescription(request.description());
        company.setWebsite(request.website());
        company.setAddress(request.address());
        company.setPhone(request.phone());
        company.setLogoUrl(request.logoUrl());

        return toResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public CompanyDashboardResponse getDashboard(AppUser user) {
        Company company = getCompany(user);
        LocalDate today = LocalDate.now();
        var offers = offerRepository.findByCompanyId(company.getId());
        long expired = offers.stream().filter(offer -> offer.getApplicationDeadline() != null
            && offer.getApplicationDeadline().isBefore(today)).count();
        List<NotificationResponse> notifications = notificationRepository
            .findByUserIdOrderByCreatedAtDesc(user.getId()).stream().limit(5)
            .map(NotificationResponse::from).toList();

        return new CompanyDashboardResponse(
            offers.size(),
            offers.stream().filter(offer -> offer.isPublished()
                && (offer.getApplicationDeadline() == null || !offer.getApplicationDeadline().isBefore(today))).count(),
            expired,
            applicationRepository.countByOfferCompanyId(company.getId()),
            applicationRepository.countByOfferCompanyIdAndStatus(company.getId(), ApplicationStatus.PENDING),
            applicationRepository.countByOfferCompanyIdAndStatus(company.getId(), ApplicationStatus.ACCEPTED),
            applicationRepository.countByOfferCompanyIdAndStatus(company.getId(), ApplicationStatus.REJECTED),
            notifications);
    }

    private CompanyProfileResponse toResponse(Company company) {

        return new CompanyProfileResponse(
            company.getId(),
            company.getCompanyName(),
            company.getIndustry(),
            company.getDescription(),
            company.getWebsite(),
            company.getAddress(),
            company.getPhone(),
            company.getLogoUrl(),
            company.isVerified()
        );
    }
}
