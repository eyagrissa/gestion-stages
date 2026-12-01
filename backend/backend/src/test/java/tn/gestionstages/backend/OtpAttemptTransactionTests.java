package tn.gestionstages.backend;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.EmailOtp;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.EmailOtpRepository;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.OtpAttemptService;
import tn.gestionstages.backend.service.OtpVerificationResult;

@DataJpaTest
@Import(OtpAttemptService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OtpAttemptTransactionTests {
    @Autowired private UserRepository userRepository;
    @Autowired private EmailOtpRepository otpRepository;
    @Autowired private OtpAttemptService attemptService;

    @Test
    void fifthWrongAttemptIsPersistedAndCodeIsBlocked() {
        AppUser user = new AppUser();
        user.setFullName("OTP Transaction");
        user.setEmail("otp-transaction@example.com");
        user.setPasswordHash("$2a$10$test");
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setEmailVerified(false);
        user = userRepository.saveAndFlush(user);

        EmailOtp otp = new EmailOtp();
        otp.setUser(user);
        otp.setCodeHash("code-that-does-not-match");
        otp.setCreatedAt(LocalDateTime.now());
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setResendAvailableAt(LocalDateTime.now());
        otp.setAttempts(0);
        otp.setUsed(false);
        otpRepository.saveAndFlush(otp);

        for (int i = 1; i <= 4; i++) {
            OtpVerificationResult result = attemptService.processAttempt(user.getEmail(), "another-code");
            assertEquals(OtpVerificationResult.Outcome.INCORRECT, result.outcome());
        }

        OtpVerificationResult fifth = attemptService.processAttempt(user.getEmail(), "another-code");
        assertEquals(OtpVerificationResult.Outcome.BLOCKED, fifth.outcome());

        EmailOtp persisted = otpRepository.findById(otp.getId()).orElseThrow();
        assertEquals(5, persisted.getAttempts());
        assertTrue(persisted.isUsed());

        OtpVerificationResult reuse = attemptService.processAttempt(user.getEmail(), "another-code");
        assertEquals(OtpVerificationResult.Outcome.USED, reuse.outcome());
    }

    @Test
    void validAttemptVerifiesAndExpiredAttemptIsRejected() {
        AppUser user = new AppUser();
        user.setFullName("OTP Valid");
        user.setEmail("otp-valid@example.com");
        user.setPasswordHash("$2a$10$test");
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setEmailVerified(false);
        user = userRepository.saveAndFlush(user);

        EmailOtp otp = new EmailOtp();
        otp.setUser(user);
        otp.setCodeHash("123456");
        otp.setCreatedAt(LocalDateTime.now());
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setResendAvailableAt(LocalDateTime.now());
        otp.setAttempts(0);
        otp.setUsed(false);
        otpRepository.saveAndFlush(otp);

        OtpVerificationResult valid = attemptService.processAttempt(user.getEmail(), "123456");
        assertEquals(OtpVerificationResult.Outcome.VERIFIED, valid.outcome());
        assertTrue(userRepository.findById(user.getId()).orElseThrow().isEmailVerified());
    }

    @Test
    void expiredOtpIsRejected() {
        AppUser user = new AppUser();
        user.setFullName("OTP Expired");
        user.setEmail("otp-expired@example.com");
        user.setPasswordHash("$2a$10$test");
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setEmailVerified(false);
        user = userRepository.saveAndFlush(user);

        EmailOtp otp = new EmailOtp();
        otp.setUser(user);
        otp.setCodeHash("999999");
        otp.setCreatedAt(LocalDateTime.now().minusMinutes(6));
        otp.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        otp.setResendAvailableAt(LocalDateTime.now());
        otp.setAttempts(0);
        otp.setUsed(false);
        otpRepository.saveAndFlush(otp);

        OtpVerificationResult expired = attemptService.processAttempt(user.getEmail(), "999999");
        assertEquals(OtpVerificationResult.Outcome.EXPIRED, expired.outcome());
    }
}
