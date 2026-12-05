package tn.gestionstages.backend.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.mail.internet.MimeMessage;
import tn.gestionstages.backend.entity.AppUser;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final Map<String, String> devOtpStore = new ConcurrentHashMap<>();

    @Value("${app.mail.from:no-reply@stagia.local}")
    private String mailFrom;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${app.mail.dev-fallback:false}")
    private boolean devFallback;

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public void send(AppUser user, String subject, String text) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || user == null || user.getEmail() == null) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception ignored) {
            // Notifications ordinary remain non-blocking.
        }
    }

    public void sendOtpEmail(AppUser user, String otp) {
        sendCodeEmail(
                user,
                otp,
                "Votre code de vérification StageFlow",
                "Vérification de votre adresse email",
                "Bonjour %s, utilisez le code suivant pour activer votre compte StageFlow :"
        );
    }

    public void sendPasswordResetEmail(AppUser user, String otp) {
        sendCodeEmail(
                user,
                otp,
                "Réinitialisation de votre mot de passe StageFlow",
                "Réinitialisation du mot de passe",
                "Bonjour %s, utilisez le code suivant pour réinitialiser votre mot de passe :"
        );
    }

    private void sendCodeEmail(AppUser user, String otp, String subject, String heading, String introTemplate) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailHost == null || mailHost.isBlank()) {
            if (devFallback) {
                devOtpStore.put(user.getEmail().toLowerCase(), otp);
                log.info("[STAGEFLOW DEV MAIL] Destinataire: {} | Sujet: {} | Code OTP: {}", user.getEmail(), subject, otp);
                return;
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service SMTP n'est pas configuré. Le code OTP n'a pas été envoyé.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(user.getEmail());
            helper.setSubject(subject);
            String html = """
                <html><body style="font-family:Arial,sans-serif;color:#1e293b;background:#fdf4ff;padding:24px">
                  <table role="presentation" style="max-width:560px;margin:auto;background:white;border-radius:20px;padding:32px;border:1px solid #f3e8ff">
                    <tr><td>
                      <div style="font-size:24px;font-weight:800;color:#7c3aed">StageFlow</div>
                      <h1 style="font-size:22px">%s</h1>
                      <p>%s</p>
                      <div style="font-size:34px;letter-spacing:10px;font-weight:800;color:#6d28d9;text-align:center;padding:18px;background:#f5f3ff;border-radius:14px">%s</div>
                      <p><strong>Ce code expire dans 10 minutes.</strong></p>
                      <p style="color:#64748b;font-size:13px">Pour votre sécurité, ne partagez jamais ce code.</p>
                    </td></tr>
                  </table>
                </body></html>
                """.formatted(heading, introTemplate.formatted(user.getFullName()), otp);
            helper.setText(html, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) {
            log.error("Erreur SMTP lors de l'envoi à {} : {}", user.getEmail(), e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Impossible d'envoyer l'email de vérification. Vérifiez la configuration SMTP.", e);
        }
    }

    public String getDevOtpIfActive(String email) {
        if (!devFallback || (mailSenderProvider.getIfAvailable() != null && mailHost != null && !mailHost.isBlank()) || email == null) {
            return null;
        }
        return devOtpStore.get(email.trim().toLowerCase());
    }
}
