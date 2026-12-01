package tn.gestionstages.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.gestionstages.backend.dto.NotificationResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getMyNotifications(@AuthenticationPrincipal AppUser user) {
        return notificationService.getMyNotifications(user);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(@AuthenticationPrincipal AppUser user) {
        return Map.of("count", notificationService.getUnreadCount(user));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@AuthenticationPrincipal AppUser user, @PathVariable Long id) {
        return notificationService.markRead(user, id);
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal AppUser user) {
        notificationService.markAllRead(user);
        return ResponseEntity.noContent().build();
    }
}
