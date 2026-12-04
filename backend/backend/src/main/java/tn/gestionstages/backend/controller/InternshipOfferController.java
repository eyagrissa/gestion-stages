package tn.gestionstages.backend.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.gestionstages.backend.dto.InternshipOfferRequest;
import tn.gestionstages.backend.dto.InternshipOfferResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.InternshipOffer;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.service.InternshipOfferService;

@RestController
@RequestMapping("/api/offers")
public class InternshipOfferController {

    private final InternshipOfferService offerService;

    public InternshipOfferController(InternshipOfferService offerService) {
        this.offerService = offerService;
    }

    private void requireCompany(AppUser user) {
        if (user == null || user.getRole() != Role.COMPANY) {
            throw new AccessDeniedException(
                    "Only companies can manage internship offers");
        }
    }

    // Create an offer
    @PostMapping
    public ResponseEntity<InternshipOfferResponse> createOffer(
            @AuthenticationPrincipal AppUser user,
            @Valid @RequestBody InternshipOfferRequest request) {

        requireCompany(user);

        InternshipOffer offer =
                offerService.createOffer(user.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(InternshipOfferResponse.from(offer));
    }

    // Get all published offers
    @GetMapping
    public ResponseEntity<List<InternshipOfferResponse>> getPublishedOffers(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        Page<InternshipOffer> offersPage = offerService.getPublishedOffers(pageable);

        List<InternshipOfferResponse> offers = offersPage.getContent()
                .stream()
                .map(InternshipOfferResponse::from)
                .toList();

        return ResponseEntity.ok(offers);
    }

    // Get offers belonging to the authenticated company
    @GetMapping("/my")
    public ResponseEntity<List<InternshipOfferResponse>> getMyOffers(
            @AuthenticationPrincipal AppUser user) {

        requireCompany(user);

        List<InternshipOfferResponse> offers =
                offerService.getCompanyOffers(user.getId())
                        .stream()
                        .map(InternshipOfferResponse::from)
                        .toList();

        return ResponseEntity.ok(offers);
    }

    // Get one published offer
    @GetMapping("/{id}")
    public ResponseEntity<InternshipOfferResponse> getOffer(
            @PathVariable Long id) {

        InternshipOffer offer = offerService.getPublishedOffer(id);

        return ResponseEntity.ok(
                InternshipOfferResponse.from(offer));
    }

    // Update an offer
    @PutMapping("/{id}")
    public ResponseEntity<InternshipOfferResponse> updateOffer(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser user,
            @Valid @RequestBody InternshipOfferRequest request) {

        requireCompany(user);

        InternshipOffer offer =
                offerService.updateOffer(id, user.getId(), request);

        return ResponseEntity.ok(
                InternshipOfferResponse.from(offer));
    }

    // Publish or unpublish an offer
    @PatchMapping("/{id}/publish")
    public ResponseEntity<InternshipOfferResponse> setPublished(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser user,
            @RequestParam boolean published) {

        requireCompany(user);

        InternshipOffer offer =
                offerService.setPublished(id, user.getId(), published);

        return ResponseEntity.ok(
                InternshipOfferResponse.from(offer));
    }

    // Delete an offer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffer(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser user) {

        requireCompany(user);

        offerService.deleteOffer(id, user.getId());

        return ResponseEntity.noContent().build();
    }

    // Search offers with filters, sorting, and pagination
    @GetMapping("/search")
    public ResponseEntity<Page<InternshipOfferResponse>> searchPublishedOffers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String internshipType,
            @RequestParam(required = false) String domain,
            @RequestParam(required = false) String duration,
            @RequestParam(required = false) String sort,
            @PageableDefault(size = 12, sort = "createdAt") Pageable pageable) {

        Page<InternshipOfferResponse> result =
                offerService.searchPublishedOffers(keyword, company, location,
                                internshipType, domain, duration, sort, pageable)
                        .map(InternshipOfferResponse::from);
        return ResponseEntity.ok(result);
    }
}
