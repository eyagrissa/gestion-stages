package tn.gestionstages.backend.dto;

import java.util.List;

public record StudentDashboardResponse(
    long totalApplications,
    long pendingApplications,
    long acceptedApplications,
    long rejectedApplications,
    List<InternshipOfferResponse> recentOffers,
    List<NotificationResponse> recentNotifications
) {}
