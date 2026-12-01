package tn.gestionstages.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.gestionstages.backend.dto.AuthMessageResponse;
import tn.gestionstages.backend.dto.AuthResponse;
import tn.gestionstages.backend.dto.LoginRequest;
import tn.gestionstages.backend.dto.RegisterRequest;
import tn.gestionstages.backend.dto.ResendOtpRequest;
import tn.gestionstages.backend.dto.UserResponse;
import tn.gestionstages.backend.dto.VerificationStatusResponse;
import tn.gestionstages.backend.dto.VerifyEmailRequest;
import tn.gestionstages.backend.service.AuthService;
import tn.gestionstages.backend.service.EmailOtpService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailOtpService emailOtpService;

    public AuthController(AuthService authService, EmailOtpService emailOtpService) {
        this.authService = authService;
        this.emailOtpService = emailOtpService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<AuthMessageResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        emailOtpService.verify(request.email(), request.otp());
        return ResponseEntity.ok(new AuthMessageResponse("Adresse email vérifiée avec succès.", true));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<AuthMessageResponse> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        emailOtpService.resend(request.email());
        return ResponseEntity.ok(new AuthMessageResponse("Un nouveau code OTP a été envoyé.", false));
    }

    @GetMapping("/verification-status")
    public ResponseEntity<VerificationStatusResponse> getVerificationStatus(@RequestParam String email) {
        VerificationStatusResponse response = emailOtpService.status(email);
        return ResponseEntity.ok(response);
    }
}
