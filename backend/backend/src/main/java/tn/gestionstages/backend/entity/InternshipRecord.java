package tn.gestionstages.backend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "internship_records")
@Getter @Setter @NoArgsConstructor
public class InternshipRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional=false)
    @JoinColumn(name="application_id", nullable=false, unique=true)
    private InternshipApplication application;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private StageStatus status = StageStatus.APPLICATION_ACCEPTED;

    private String studentInformation;
    private String academicSupervisor;
    private String directorValidation;
    private String juryPresident;
    private String juryReporter;
    private LocalDate defenseDate;
    private String defenseLocation;
    private String finalDecision;

    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void onCreate(){createdAt=LocalDateTime.now();updatedAt=createdAt;}
    @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
}
