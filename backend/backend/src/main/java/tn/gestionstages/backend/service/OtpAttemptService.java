package tn.gestionstages.backend.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.EmailOtp;
import tn.gestionstages.backend.repository.EmailOtpRepository;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.OtpVerificationResult.Outcome;

@Service
public class OtpAttemptService {
    private final EmailOtpRepository otpRepository;
    private final UserRepository userRepository;

    public OtpAttemptService(EmailOtpRepository otpRepository, UserRepository userRepository) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public OtpVerificationResult processAttempt(String normalizedEmail, String otpHash) {
        return processAttempt(normalizedEmail, otpHash, true);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public OtpVerificationResult processAttempt(String normalizedEmail, String otpHash, boolean emailVerificationFlow) {
        AppUser user = userRepository.findByEmail(normalizedEmail).orElse(null);
        if (user == null) return new OtpVerificationResult(Outcome.NO_ACTIVE_CODE, 0, false);
        if (emailVerificationFlow && user.isEmailVerified()) {
            return new OtpVerificationResult(Outcome.ACCOUNT_ALREADY_VERIFIED, 0, true);
        }

        EmailOtp record = otpRepository.findByUserId(user.getId()).orElse(null);
        if (record == null) return new OtpVerificationResult(Outcome.NO_ACTIVE_CODE, 0, false);
        if (record.isUsed()) return new OtpVerificationResult(Outcome.USED, 0, false);
        if (record.getExpiresAt().isBefore(LocalDateTime.now())) return new OtpVerificationResult(Outcome.EXPIRED, 0, false);
        if (record.getAttempts() >= 5) return new OtpVerificationResult(Outcome.BLOCKED, 0, false);

        if (!constantTimeEquals(record.getCodeHash(), otpHash)) {
            int attempts = record.getAttempts() + 1;
            record.setAttempts(attempts);
            if (attempts >= 5) record.setUsed(true);
            otpRepository.saveAndFlush(record);
            if (attempts >= 5) return new OtpVerificationResult(Outcome.BLOCKED, 0, false);
            return new OtpVerificationResult(Outcome.INCORRECT, 5 - attempts, false);
        }

        record.setUsed(true);
        record.setAttempts(record.getAttempts() + 1);
        otpRepository.saveAndFlush(record);
        if (emailVerificationFlow) {
            user.setEmailVerified(true);
            userRepository.saveAndFlush(user);
        }
        return new OtpVerificationResult(Outcome.VERIFIED, 0, true);
    }

    private boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null || left.length() != right.length()) return false;
        int result = 0;
        for (int i = 0; i < left.length(); i++) result |= left.charAt(i) ^ right.charAt(i);
        return result == 0;
    }
}
