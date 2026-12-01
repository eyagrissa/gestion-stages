package tn.gestionstages.backend.dto;

public record VerificationStatusResponse(boolean exists, boolean emailVerified, long resendAvailableInSeconds) {}
