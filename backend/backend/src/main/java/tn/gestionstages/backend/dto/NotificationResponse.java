package tn.gestionstages.backend.dto;

import java.time.LocalDateTime;

import tn.gestionstages.backend.entity.Notification;

public record NotificationResponse(
    Long id,
    String type,
    String message,
    String resourceUrl,
    boolean read,
    LocalDateTime createdAt
) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
            notification.getId(), notification.getType(), notification.getMessage(),
            notification.getResourceUrl(), notification.isRead(), notification.getCreatedAt());
    }
}
