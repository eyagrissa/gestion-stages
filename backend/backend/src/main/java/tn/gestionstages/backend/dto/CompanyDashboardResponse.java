package tn.gestionstages.backend.dto;

import java.util.List;

public record CompanyDashboardResponse(
    long totalOffers,
    long activeOffers,
    long expiredOffers,
    long totalApplications,
    long pendingApplications,
    long acceptedApplications,
    long rejectedApplications,
    List<NotificationResponse> recentNotifications
) {}
