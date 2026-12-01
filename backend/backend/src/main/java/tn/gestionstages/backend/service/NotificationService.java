package tn.gestionstages.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import tn.gestionstages.backend.dto.NotificationResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Notification;
import tn.gestionstages.backend.repository.NotificationRepository;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository, EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(AppUser user) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
            .map(NotificationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(AppUser user) {
        return notificationRepository.countByUserIdAndReadFalse(user.getId());
    }

    @Transactional
    public NotificationResponse markRead(AppUser user, Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot update this notification");
        }
        notification.setRead(true);
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllRead(AppUser user) {
        notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
            .filter(notification -> !notification.isRead())
            .forEach(notification -> notification.setRead(true));
    }

    @Transactional
    public Notification create(AppUser user, String type, String message, String resourceUrl) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(message);
        notification.setResourceUrl(resourceUrl);
        Notification saved = notificationRepository.save(notification);
        emailService.send(user, "Notification STAGIA — " + type, message);
        return saved;
    }
}
