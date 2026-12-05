package tn.gestionstages.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.gestionstages.backend.entity.DirectMessage;

public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {
    List<DirectMessage> findBySenderIdOrRecipientIdOrderBySentAtDesc(Long senderId, Long recipientId);
}
