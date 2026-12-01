package tn.gestionstages.backend;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import tn.gestionstages.backend.dto.LoginRequest;
import tn.gestionstages.backend.dto.RegisterRequest;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Company;
import tn.gestionstages.backend.entity.EmailOtp;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.CompanyRepository;
import tn.gestionstages.backend.repository.EmailOtpRepository;
import tn.gestionstages.backend.repository.StudentRepository;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.AuthService;
import tn.gestionstages.backend.service.EmailOtpService;
import tn.gestionstages.backend.service.EmailService;
import tn.gestionstages.backend.service.JwtService;
import tn.gestionstages.backend.service.OtpAttemptService;

class AuthOtpServiceTests {
    private UserRepository users;
    private StudentRepository students;
    private CompanyRepository companies;
    private EmailOtpRepository otpRepository;
    private EmailService emailService;
    private EmailOtpService otpService;
    private OtpAttemptService attemptService;

    @BeforeEach
    void setup() {
        users = mock(UserRepository.class);
        students = mock(StudentRepository.class);
        companies = mock(CompanyRepository.class);
        otpRepository = mock(EmailOtpRepository.class);
        emailService = mock(EmailService.class);
        attemptService = new OtpAttemptService(otpRepository, users);
        otpService = new EmailOtpService(otpRepository, users, emailService, attemptService);
        ReflectionTestUtils.setField(otpService, "otpSecret", "test-secret-key-for-otp-hmac");
    }

    @Test
    void studentRegistrationCreatesUnverifiedAccountAndSendsOtp() {
        when(users.existsByEmail("student@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0); user.setId(10L); return user;
        });

        JwtService jwt = mock(JwtService.class);
        AuthService auth = new AuthService(users, students, companies, new BCryptPasswordEncoder(), jwt, otpService);
        auth.register(new RegisterRequest("Student Test", "student@example.com", "password123", Role.STUDENT, null));

        verify(students).save(any());
        verify(emailService).sendOtpEmail(any(AppUser.class), anyString());
        verify(users).save(argThat(user -> !user.isEmailVerified() && user.isEnabled()));
    }

    @Test
    void companyRegistrationCreatesUnverifiedCompanyProfile() {
        when(users.existsByEmail("company@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> { AppUser user=invocation.getArgument(0);user.setId(11L);return user; });
        AuthService auth=new AuthService(users,students,companies,new BCryptPasswordEncoder(),mock(JwtService.class),otpService);
        auth.register(new RegisterRequest("Company Test","company@example.com","password123",Role.COMPANY,"STAGIA SARL"));
        verify(companies).save(argThat(company -> !company.isVerified()));
    }

    @Test
    void loginBeforeEmailVerificationIsForbidden() {
        AppUser user=new AppUser(); user.setId(1L);user.setEmail("test@example.com");user.setRole(Role.STUDENT);user.setEnabled(true);user.setEmailVerified(false);
        user.setPasswordHash(new BCryptPasswordEncoder().encode("password123"));
        when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        AuthService auth=new AuthService(users,students,companies,new BCryptPasswordEncoder(),mock(JwtService.class),otpService);
        assertThrows(ResponseStatusException.class, () -> auth.login(new LoginRequest("test@example.com","password123")));
    }

    @Test
    void validOtpVerifiesAccountAndRejectsReuse() {
        AppUser user=new AppUser(); user.setId(1L);user.setEmail("test@example.com");user.setEmailVerified(false);user.setEnabled(true);
        when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(otpRepository.findByUserId(1L)).thenAnswer(invocation -> {
            EmailOtp record=new EmailOtp();record.setUser(user);record.setCodeHash((String) ReflectionTestUtils.invokeMethod(otpService,"hash","123456"));record.setExpiresAt(LocalDateTime.now().plusMinutes(5));record.setCreatedAt(LocalDateTime.now());record.setResendAvailableAt(LocalDateTime.now().plusSeconds(60));record.setAttempts(0);record.setUsed(false);return Optional.of(record);
        });
        otpService.verify("test@example.com","123456");
        assertTrue(user.isEmailVerified());
        verify(users).saveAndFlush(user);

        // Rebuild the OTP as used for reuse behavior.
        EmailOtp used=new EmailOtp();used.setUser(user);used.setUsed(true);used.setCodeHash("unused");used.setExpiresAt(LocalDateTime.now().plusMinutes(5));used.setCreatedAt(LocalDateTime.now());used.setResendAvailableAt(LocalDateTime.now());
        when(otpRepository.findByUserId(1L)).thenReturn(Optional.of(used));
        assertThrows(ResponseStatusException.class, () -> otpService.verify("test@example.com","123456"));
    }

    @Test
    void wrongOtpIncrementsAttemptsAndExpiresOtp() {
        AppUser user=new AppUser();user.setId(2L);user.setEmail("wrong@example.com");
        EmailOtp record=new EmailOtp();record.setUser(user);record.setCodeHash("unrelated");record.setCreatedAt(LocalDateTime.now());record.setExpiresAt(LocalDateTime.now().plusMinutes(5));record.setResendAvailableAt(LocalDateTime.now());record.setAttempts(0);
        when(users.findByEmail("wrong@example.com")).thenReturn(Optional.of(user));when(otpRepository.findByUserId(2L)).thenReturn(Optional.of(record));
        assertThrows(ResponseStatusException.class, () -> otpService.verify("wrong@example.com","000000"));
        assertEquals(1,record.getAttempts());

        record.setExpiresAt(LocalDateTime.now().minusSeconds(1));
        assertThrows(ResponseStatusException.class, () -> otpService.verify("wrong@example.com","000000"));
    }

    @Test
    void resendTooSoonIsRejectedAndFiveAttemptsAreLimited() {
        AppUser user=new AppUser();user.setId(3L);user.setEmail("resend@example.com");
        EmailOtp record=new EmailOtp();record.setUser(user);record.setCreatedAt(LocalDateTime.now());record.setExpiresAt(LocalDateTime.now().plusMinutes(5));record.setResendAvailableAt(LocalDateTime.now().plusSeconds(30));record.setAttempts(5);record.setUsed(false);record.setCodeHash("hash");
        when(users.findByEmail("resend@example.com")).thenReturn(Optional.of(user));when(otpRepository.findByUserId(3L)).thenReturn(Optional.of(record));
        assertThrows(ResponseStatusException.class, () -> otpService.resend("resend@example.com"));
        assertThrows(ResponseStatusException.class, () -> otpService.verify("resend@example.com","123456"));
    }

    @Test
    void loginAfterVerificationSucceedsAndSuspendedAccountIsRejected() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        AppUser user=new AppUser();user.setEmail("verified@example.com");user.setRole(Role.ADMIN);user.setEnabled(true);user.setEmailVerified(true);user.setPasswordHash(encoder.encode("password123"));
        JwtService jwt=mock(JwtService.class);when(jwt.generateToken(anyString(),anyString())).thenReturn("signed.jwt.token");
        when(users.findByEmail("verified@example.com")).thenReturn(Optional.of(user));
        AuthService auth=new AuthService(users,students,companies,encoder,jwt,otpService);
        assertEquals("signed.jwt.token",auth.login(new LoginRequest("verified@example.com","password123")).token());

        user.setEnabled(false);
        assertThrows(org.springframework.security.authentication.BadCredentialsException.class,
                () -> auth.login(new LoginRequest("verified@example.com","password123")));
    }

    @Test
    void smtpFailureReturnsExplicitErrorAndNoSuccessIsClaimed() {
        AppUser user=new AppUser();user.setId(4L);user.setEmail("smtp@example.com");
        doThrow(new ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,
                "Impossible d'envoyer l'email de vérification."))
                .when(emailService).sendOtpEmail(any(AppUser.class), anyString());
        assertThrows(ResponseStatusException.class, () -> otpService.createAndSend(user));
    }

    @Test
    void otpSecretCannotBeMissingOrWeak() {
        assertThrows(IllegalStateException.class, () -> {
            EmailOtpService service = new EmailOtpService(otpRepository, users, emailService, attemptService);
            ReflectionTestUtils.setField(service, "otpSecret", "");
            service.validateOtpSecret();
        });
        assertThrows(IllegalStateException.class, () -> {
            EmailOtpService service = new EmailOtpService(otpRepository, users, emailService, attemptService);
            ReflectionTestUtils.setField(service, "otpSecret", "short-secret");
            service.validateOtpSecret();
        });
    }

    @Test
    void unapprovedCompanyRegistrationCreatesPendingCompany() {
        when(users.existsByEmail("unapproved@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> { AppUser user=invocation.getArgument(0);user.setId(12L);return user; });
        AuthService auth=new AuthService(users,students,companies,new BCryptPasswordEncoder(),mock(JwtService.class),otpService);
        RegisterRequest request = new RegisterRequest("Unapproved Company","unapproved@example.com","password123",Role.COMPANY,"UNAPPROVED SARL");
        auth.register(request);
        verify(companies).save(argThat(company -> !company.isVerified()));
    }

    @Test
    void unapprovedCompanyCannotLoginDespiteVerifiedEmail() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        AppUser user=new AppUser();user.setId(5L);user.setEmail("company-login@example.com");user.setRole(Role.COMPANY);user.setEnabled(true);user.setEmailVerified(true);user.setPasswordHash(encoder.encode("password123"));
        Company company=new Company();company.setUser(user);company.setCompanyName("Entreprise test");company.setVerified(false);
        when(users.findByEmail("company-login@example.com")).thenReturn(Optional.of(user));
        when(companies.findByUserId(5L)).thenReturn(Optional.of(company));
        AuthService auth=new AuthService(users,students,companies,encoder,mock(JwtService.class),otpService);
        assertThrows(ResponseStatusException.class, () -> auth.login(new LoginRequest("company-login@example.com","password123")));
    }
}
