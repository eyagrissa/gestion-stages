package tn.gestionstages.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "L'adresse email est obligatoire")
        @Email(message = "Adresse email invalide")
        String email
) {}
