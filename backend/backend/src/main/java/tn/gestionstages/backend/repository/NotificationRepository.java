package tn.gestionstages.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserIdAndReadFalse(Long userId);
}
