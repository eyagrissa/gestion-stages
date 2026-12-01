package tn.gestionstages.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InternshipRecordRequest(
    @NotBlank(message = "Student information is mandatory")
    @Size(max = 255, message = "Student information must not exceed 255 characters")
    String studentInformation,

    @NotBlank(message = "Academic supervisor is mandatory")
    @Size(max = 255, message = "Academic supervisor must not exceed 255 characters")
    String academicSupervisor,

    @NotBlank(message = "Director validation is mandatory")
    @Size(max = 255, message = "Director validation must not exceed 255 characters")
    String directorValidation,

    @NotBlank(message = "Jury president is mandatory")
    @Size(max = 255, message = "Jury president must not exceed 255 characters")
    String juryPresident,

    @NotBlank(message = "Jury reporter is mandatory")
    @Size(max = 255, message = "Jury reporter must not exceed 255 characters")
    String juryReporter,

    @NotBlank(message = "Defense date is mandatory")
    LocalDate defenseDate,

    @NotBlank(message = "Defense location is mandatory")
    @Size(max = 255, message = "Defense location must not exceed 255 characters")
    String defenseLocation,

    @NotBlank(message = "Final decision is mandatory")
    @Size(max = 255, message = "Final decision must not exceed 255 characters")
    String finalDecision
) {}
