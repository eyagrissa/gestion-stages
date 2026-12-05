package tn.gestionstages.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "L'adresse email est obligatoire")
        @Email(message = "Adresse email invalide")
        String email,

        @NotBlank(message = "Le code de vérification est obligatoire")
        @Pattern(regexp = "\\d{6}", message = "Le code doit contenir exactement 6 chiffres")
        String otp,

        @NotBlank(message = "Le nouveau mot de passe est obligatoire")
        @Size(min = 8, max = 128, message = "Le mot de passe doit contenir au moins 8 caractères")
        String newPassword
) {}
