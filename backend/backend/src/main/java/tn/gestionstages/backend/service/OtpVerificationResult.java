package tn.gestionstages.backend.service;

public record OtpVerificationResult(
        Outcome outcome,
        int attemptsRemaining,
        boolean emailVerified
) {
    public enum Outcome {
        VERIFIED,
        INCORRECT,
        BLOCKED,
        EXPIRED,
        USED,
        NO_ACTIVE_CODE,
        ACCOUNT_ALREADY_VERIFIED
    }
}
