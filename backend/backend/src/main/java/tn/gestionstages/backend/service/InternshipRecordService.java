package tn.gestionstages.backend.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import tn.gestionstages.backend.dto.InternshipRecordRequest;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.InternshipApplication;
import tn.gestionstages.backend.entity.InternshipRecord;
import tn.gestionstages.backend.entity.StageStatus;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipRecordRepository;

@Service
@Transactional
public class InternshipRecordService {
    private final InternshipRecordRepository recordRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    public InternshipRecordService(InternshipRecordRepository recordRepository,
                                   InternshipApplicationRepository applicationRepository,
                                   NotificationService notificationService) {
        this.recordRepository=recordRepository;this.applicationRepository=applicationRepository;this.notificationService=notificationService;
    }

    public InternshipRecord createFromAcceptedApplication(Long applicationId, AppUser user){
        InternshipApplication application=applicationRepository.findById(applicationId).orElseThrow(()->new EntityNotFoundException("Candidature introuvable"));
        if(application.getStatus()!=ApplicationStatus.ACCEPTED) throw new IllegalStateException("Seule une candidature acceptée peut créer un dossier de stage");
        boolean owner=application.getStudent().getUser().getId().equals(user.getId());
        boolean company=application.getOffer().getCompany().getUser().getId().equals(user.getId());
        if(!owner&&!company&&user.getRole()!=Role.ADMIN) throw new AccessDeniedException("Accès refusé");
        if(recordRepository.findByApplicationId(applicationId).isPresent()) throw new IllegalStateException("Dossier de stage déjà créé");
        InternshipRecord record=new InternshipRecord();record.setApplication(application);record.setStatus(StageStatus.APPLICATION_ACCEPTED);
        return recordRepository.save(record);
    }

    public InternshipRecord updateStudentInformation(Long recordId, AppUser user, InternshipRecordRequest request){
        if (request.studentInformation()==null || request.studentInformation().isBlank()) throw new IllegalArgumentException("Les informations du stage sont obligatoires");
        InternshipRecord record=findRecord(recordId);
        requireStudent(record,user);
        requireStatus(record, StageStatus.APPLICATION_ACCEPTED);
        record.setStudentInformation(request.studentInformation().trim());record.setStatus(StageStatus.INFORMATION_COMPLETED);
        notificationService.create(record.getApplication().getOffer().getCompany().getUser(),"STAGE_INFORMATION","Informations du stage renseignées.","/company/applications");
        return recordRepository.save(record);
    }

    public InternshipRecord assignSupervisor(Long recordId, AppUser user, InternshipRecordRequest request){
        if(request.academicSupervisor()==null || request.academicSupervisor().isBlank()) throw new IllegalArgumentException("L'encadrant pédagogique est obligatoire");
        InternshipRecord record=findRecord(recordId);requireCompanyOrAdmin(record,user);
        requireStatusIn(record, StageStatus.INFORMATION_COMPLETED, StageStatus.SUPERVISOR_ASSIGNED);
        record.setAcademicSupervisor(request.academicSupervisor().trim());record.setStatus(StageStatus.SUPERVISOR_ASSIGNED);return recordRepository.save(record);
    }

    public InternshipRecord directorValidate(Long recordId, AppUser user, InternshipRecordRequest request){
        if(request.directorValidation()==null || request.directorValidation().isBlank()) throw new IllegalArgumentException("La validation du directeur est obligatoire");
        InternshipRecord record=findRecord(recordId);
        if(user.getRole()!=Role.ADMIN && user.getRole()!=Role.DIRECTOR) throw new AccessDeniedException("Réservé à l’administration/direction");
        requireStatusIn(record, StageStatus.SUPERVISOR_ASSIGNED, StageStatus.DIRECTOR_VALIDATED);
        record.setDirectorValidation(request.directorValidation().trim());record.setStatus(StageStatus.DIRECTOR_VALIDATED);return recordRepository.save(record);
    }

    public InternshipRecord scheduleDefense(Long recordId, AppUser user, InternshipRecordRequest request){
        if(request.juryPresident()==null || request.juryPresident().isBlank() || request.juryReporter()==null || request.juryReporter().isBlank()) throw new IllegalArgumentException("Le président et le rapporteur sont obligatoires");
        if(request.defenseDate()==null) throw new IllegalArgumentException("La date de soutenance est obligatoire");
        InternshipRecord record=findRecord(recordId);if(user.getRole()!=Role.ADMIN && user.getRole()!=Role.SECRETARY && user.getRole()!=Role.DEPARTMENT_HEAD && user.getRole()!=Role.DIRECTOR) throw new AccessDeniedException("Réservé à l’administration/scolarité");
        requireStatusIn(record, StageStatus.DIRECTOR_VALIDATED, StageStatus.DEFENSE_SCHEDULED);
        record.setJuryPresident(request.juryPresident().trim());record.setJuryReporter(request.juryReporter().trim());record.setDefenseDate(request.defenseDate());record.setDefenseLocation(request.defenseLocation());record.setStatus(StageStatus.DEFENSE_SCHEDULED);return recordRepository.save(record);
    }

    public InternshipRecord finalize(Long recordId, AppUser user, InternshipRecordRequest request){
        if(request.finalDecision()==null || request.finalDecision().isBlank()) throw new IllegalArgumentException("La décision finale est obligatoire");
        InternshipRecord record=findRecord(recordId);if(user.getRole()!=Role.ADMIN && user.getRole()!=Role.DIRECTOR && user.getRole()!=Role.SUPERVISOR) throw new AccessDeniedException("Réservé à l’administration/jury");
        requireStatusIn(record, StageStatus.DEFENSE_SCHEDULED, StageStatus.COMPLETED);
        record.setFinalDecision(request.finalDecision().trim());record.setStatus(StageStatus.COMPLETED);return recordRepository.save(record);
    }

    @Transactional(readOnly=true) public InternshipRecord getMyRecord(AppUser user){return recordRepository.findByApplicationStudentUserId(user.getId()).orElseThrow(()->new EntityNotFoundException("Aucun dossier de stage"));}
    @Transactional(readOnly=true) public List<InternshipRecord> getCompanyRecords(AppUser user){return recordRepository.findByApplicationOfferCompanyUserId(user.getId());}
    @Transactional(readOnly=true) public List<InternshipRecord> getAllRecords(){return recordRepository.findAll();}

    private InternshipRecord findRecord(Long id){return recordRepository.findById(id).orElseThrow(()->new EntityNotFoundException("Dossier de stage introuvable"));}
    private void requireStudent(InternshipRecord record,AppUser user){if(!record.getApplication().getStudent().getUser().getId().equals(user.getId()))throw new AccessDeniedException("Accès refusé");}
    private void requireCompanyOrAdmin(InternshipRecord record,AppUser user){boolean company=record.getApplication().getOffer().getCompany().getUser().getId().equals(user.getId());boolean academic=user.getRole()==Role.ADMIN||user.getRole()==Role.DEPARTMENT_HEAD||user.getRole()==Role.SECRETARY||user.getRole()==Role.DIRECTOR;if(!company&&!academic)throw new AccessDeniedException("Accès refusé");}
    private void requireStatus(InternshipRecord record, StageStatus expected){
        if(record.getStatus()!=expected){
            throw new IllegalStateException("Étape pédagogique non autorisée depuis l'état " + record.getStatus());
        }
    }

    private void requireStatusIn(InternshipRecord record, StageStatus... allowed){
        for (StageStatus s : allowed) {
            if (record.getStatus() == s) return;
        }
        throw new IllegalStateException("Action impossible depuis l'état " + record.getStatus() + ". Suivez l'ordre des étapes.");
    }
}
