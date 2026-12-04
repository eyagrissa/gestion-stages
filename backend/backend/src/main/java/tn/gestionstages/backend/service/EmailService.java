package tn.gestionstages.backend.service;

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
    @Value("${app.mail.from:no-reply@stagia.local}")
    private String mailFrom;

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
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service SMTP n'est pas configuré. Le code OTP n'a pas été envoyé.");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(user.getEmail());
            helper.setSubject("Votre code de vérification STAGIA");
            String html = """
                <html><body style="font-family:Arial,sans-serif;color:#1e293b;background:#f8fafc;padding:24px">
                  <table role="presentation" style="max-width:560px;margin:auto;background:white;border-radius:16px;padding:32px;border:1px solid #e2e8f0">
                    <tr><td>
                      <div style="font-size:24px;font-weight:800;color:#173b6c">STAGIA</div>
                      <h1 style="font-size:22px">Vérification de votre adresse email</h1>
                      <p>Bonjour %s, utilisez le code suivant pour activer votre compte STAGIA :</p>
                      <div style="font-size:34px;letter-spacing:10px;font-weight:800;color:#0f766e;text-align:center;padding:18px;background:#ecfdf5;border-radius:12px">%s</div>
                      <p><strong>Ce code expire dans 5 minutes.</strong></p>
                      <p style="color:#64748b;font-size:13px">Pour votre sécurité, ne partagez jamais ce code. STAGIA ne vous demandera jamais votre mot de passe ou votre OTP par téléphone.</p>
                    </td></tr>
                  </table>
                </body></html>
                """.formatted(user.getFullName(), otp);
            helper.setText(html, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Impossible d'envoyer l'email de vérification. Vérifiez la configuration SMTP.", e);
        }
    }
}
