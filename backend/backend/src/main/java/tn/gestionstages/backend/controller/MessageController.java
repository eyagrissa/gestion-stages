package tn.gestionstages.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.DirectMessage;
import tn.gestionstages.backend.repository.DirectMessageRepository;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.NotificationService;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final DirectMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MessageController(DirectMessageRepository messageRepository,
                             UserRepository userRepository,
                             NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public record ContactItem(Long id, String fullName, String email, String role) {}

    public record MessageView(Long id, Long senderId, String senderName, String senderRole,
                              Long recipientId, String recipientName, String recipientRole,
                              String subject, String content, boolean readByRecipient, String sentAt) {
        static MessageView from(DirectMessage m) {
            return new MessageView(
                    m.getId(),
                    m.getSender().getId(),
                    m.getSender().getFullName(),
                    m.getSender().getRole().name(),
                    m.getRecipient().getId(),
                    m.getRecipient().getFullName(),
                    m.getRecipient().getRole().name(),
                    m.getSubject(),
                    m.getContent(),
                    m.isReadByRecipient(),
                    m.getSentAt().toString()
            );
        }
    }

    public record SendMessageRequest(Long recipientId, String subject, String content) {}

    @GetMapping("/contacts")
    public List<ContactItem> contacts(@AuthenticationPrincipal AppUser me) {
        return userRepository.findAll().stream()
                .filter(u -> u.isEnabled() && !u.getId().equals(me.getId()))
                .map(u -> new ContactItem(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name()))
                .toList();
    }

    @GetMapping
    public List<MessageView> myMessages(@AuthenticationPrincipal AppUser me) {
        return messageRepository.findBySenderIdOrRecipientIdOrderBySentAtDesc(me.getId(), me.getId())
                .stream()
                .map(MessageView::from)
                .toList();
    }

    @PostMapping
    public MessageView send(@AuthenticationPrincipal AppUser me, @RequestBody SendMessageRequest req) {
        if (req.recipientId() == null || req.subject() == null || req.subject().isBlank()
                || req.content() == null || req.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Destinataire, objet et message obligatoires.");
        }
        AppUser recipient = userRepository.findById(req.recipientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destinataire introuvable."));

        DirectMessage msg = new DirectMessage();
        msg.setSender(me);
        msg.setRecipient(recipient);
        msg.setSubject(req.subject().trim());
        msg.setContent(req.content().trim());
        DirectMessage saved = messageRepository.save(msg);

        notificationService.create(recipient, "MESSAGE_RECU",
                "Nouveau message de " + me.getFullName() + " : " + msg.getSubject(), "/messages");
        return MessageView.from(saved);
    }

    @PatchMapping("/{id}/read")
    public Map<String, Boolean> markRead(@AuthenticationPrincipal AppUser me, @PathVariable Long id) {
        DirectMessage msg = messageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Message introuvable."));
        if (msg.getRecipient().getId().equals(me.getId())) {
            msg.setReadByRecipient(true);
            messageRepository.save(msg);
        }
        return Map.of("read", true);
    }
}
