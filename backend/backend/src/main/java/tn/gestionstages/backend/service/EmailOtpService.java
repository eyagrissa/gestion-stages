package tn.gestionstages.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.annotation.PostConstruct;
import tn.gestionstages.backend.dto.VerificationStatusResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.EmailOtp;
import tn.gestionstages.backend.repository.EmailOtpRepository;
import tn.gestionstages.backend.repository.UserRepository;

@Service
public class EmailOtpService {
    private final EmailOtpRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final OtpAttemptService attemptService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${APP_OTP_SECRET:}")
    private String otpSecret;

    public EmailOtpService(EmailOtpRepository otpRepository,
                           UserRepository userRepository,
                           EmailService emailService,
                           OtpAttemptService attemptService) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.attemptService = attemptService;
    }

    @PostConstruct
    public void validateOtpSecret() {
        if (otpSecret == null || otpSecret.isBlank()) {
            throw new IllegalStateException("APP_OTP_SECRET est obligatoire pour démarrer STAGIA");
        }
        byte[] secretBytes = otpSecret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("APP_OTP_SECRET doit contenir au moins 32 octets");
        }

        String lower = otpSecret.toLowerCase();
        if (lower.contains("changeme") || lower.contains("change-this")
                || lower.matches("(.)\\1{31,}")) {
            throw new IllegalStateException("APP_OTP_SECRET est trop faible");
        }
    }

    @Transactional
    public void createAndSend(AppUser user) {
        createAndSendInternal(user, false);
    }

    @Transactional
    public void createAndSendPasswordReset(AppUser user) {
        createAndSendInternal(user, true);
    }

    private void createAndSendInternal(AppUser user, boolean passwordReset) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adresse email invalide.");
        }

        String otp = generateOtp();
        LocalDateTime now = LocalDateTime.now();

        EmailOtp existing = otpRepository.findByUserId(user.getId()).orElse(null);
        String oldHash = existing == null ? null : existing.getCodeHash();
        LocalDateTime oldCreatedAt = existing == null ? null : existing.getCreatedAt();
        LocalDateTime oldExpiresAt = existing == null ? null : existing.getExpiresAt();
        LocalDateTime oldResendAt = existing == null ? null : existing.getResendAvailableAt();
        Integer oldAttempts = existing == null ? null : existing.getAttempts();
        Boolean oldUsed = existing == null ? null : existing.isUsed();

        EmailOtp record = existing == null ? new EmailOtp() : existing;
        record.setUser(user);
        record.setCodeHash(hash(otp));
        record.setCreatedAt(now);
        record.setExpiresAt(now.plusMinutes(10));
        record.setResendAvailableAt(now.plusSeconds(60));
        record.setAttempts(0);
        record.setUsed(false);

        otpRepository.saveAndFlush(record);

        try {
            if (passwordReset) {
                emailService.sendPasswordResetEmail(user, otp);
            } else {
                emailService.sendOtpEmail(user, otp);
            }
        } catch (RuntimeException emailFailure) {
            if (existing == null) {
                otpRepository.delete(record);
                otpRepository.flush();
            } else {
                existing.setCodeHash(oldHash);
                existing.setCreatedAt(oldCreatedAt);
                existing.setExpiresAt(oldExpiresAt);
                existing.setResendAvailableAt(oldResendAt);
                existing.setAttempts(oldAttempts);
                existing.setUsed(oldUsed);
                otpRepository.saveAndFlush(existing);
            }
            throw emailFailure;
        }
    }

    @Transactional
    public void resend(String email) {
        String normalized = normalizeEmail(email);
        AppUser user = userRepository.findByEmail(normalized)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable."));
        if (user.isEmailVerified()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette adresse email est déjà vérifiée.");
        }

        EmailOtp existing = otpRepository.findByUserId(user.getId()).orElse(null);
        if (existing != null && existing.getResendAvailableAt().isAfter(LocalDateTime.now())) {
            long seconds = Math.max(0, Duration.between(LocalDateTime.now(), existing.getResendAvailableAt()).getSeconds());
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Veuillez patienter " + seconds + " secondes avant un nouveau renvoi.");
        }
        createAndSend(user);
    }

    public void verify(String email, String otp) {
        verifyInternal(email, otp, true);
    }

    public void verifyPasswordReset(String email, String otp) {
        verifyInternal(email, otp, false);
    }

    private void verifyInternal(String email, String otp, boolean emailVerificationFlow) {
        String normalized = normalizeEmail(email);
        if (otp == null || !otp.matches("\\d{6}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le code OTP doit contenir exactement 6 chiffres.");
        }

        OtpVerificationResult result = attemptService.processAttempt(normalized, hash(otp), emailVerificationFlow);
        switch (result.outcome()) {
            case VERIFIED -> { }
            case ACCOUNT_ALREADY_VERIFIED -> throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette adresse email est déjà vérifiée.");
            case USED -> throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce code OTP a déjà été utilisé.");
            case EXPIRED -> throw new ResponseStatusException(HttpStatus.GONE,
                    "Le code OTP a expiré. Demandez un nouveau code.");
            case NO_ACTIVE_CODE -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Aucun code OTP actif.");
            case BLOCKED -> throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Nombre maximal de tentatives atteint. Demandez un nouveau code.");
            case INCORRECT -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Code OTP incorrect. " + result.attemptsRemaining() + " tentative(s) restante(s).");
        }
    }

    @Transactional(readOnly=true)
    public VerificationStatusResponse status(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adresse email obligatoire.");
        }
        String normalized = normalizeEmail(email);
        return userRepository.findByEmail(normalized).map(user -> {
            EmailOtp otp = otpRepository.findByUserId(user.getId()).orElse(null);
            long seconds = 0;
            if (!user.isEmailVerified() && otp != null) {
                seconds = Math.max(0, Duration.between(LocalDateTime.now(), otp.getResendAvailableAt()).getSeconds());
            }
            return new VerificationStatusResponse(true, user.isEmailVerified(), seconds);
        }).orElse(new VerificationStatusResponse(false, false, 0));
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Adresse email obligatoire.");
        }
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private AppUser findUser(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable."));
    }

    private String generateOtp() {
        int value = secureRandom.nextInt(1_000_000);
        return String.format("%06d", value);
    }

    public String hash(String otp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(otpSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(otp.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de protéger l'OTP", e);
        }
    }
}
