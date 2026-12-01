package tn.gestionstages.backend;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import tn.gestionstages.backend.dto.InternshipRecordRequest;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.entity.Company;
import tn.gestionstages.backend.entity.InternshipApplication;
import tn.gestionstages.backend.entity.InternshipOffer;
import tn.gestionstages.backend.entity.InternshipRecord;
import tn.gestionstages.backend.entity.StageStatus;
import tn.gestionstages.backend.entity.Student;
import tn.gestionstages.backend.enums.ApplicationStatus;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.repository.InternshipApplicationRepository;
import tn.gestionstages.backend.repository.InternshipRecordRepository;
import tn.gestionstages.backend.service.InternshipRecordService;
import tn.gestionstages.backend.service.NotificationService;

class InternshipRecordServiceTests {
    @Test
    void acceptedApplicationCreatesRecordAndInvalidTransitionIsRejected() {
        InternshipRecordRepository records=mock(InternshipRecordRepository.class);
        InternshipApplicationRepository applications=mock(InternshipApplicationRepository.class);
        NotificationService notifications=mock(NotificationService.class);

        AppUser studentUser=new AppUser();studentUser.setId(1L);studentUser.setRole(Role.STUDENT);
        Student student=new Student();student.setId(10L);student.setUser(studentUser);
        AppUser companyUser=new AppUser();companyUser.setId(2L);companyUser.setRole(Role.COMPANY);
        Company company=new Company();company.setId(20L);company.setUser(companyUser);
        InternshipOffer offer=new InternshipOffer();offer.setId(30L);offer.setCompany(company);
        InternshipApplication application=new InternshipApplication();application.setId(40L);application.setStudent(student);application.setOffer(offer);application.setStatus(ApplicationStatus.ACCEPTED);

        when(applications.findById(40L)).thenReturn(Optional.of(application));
        when(records.findByApplicationId(40L)).thenReturn(Optional.empty());
        when(records.save(any(InternshipRecord.class))).thenAnswer(i->i.getArgument(0));

        InternshipRecordService service=new InternshipRecordService(records,applications,notifications);
        InternshipRecord record=service.createFromAcceptedApplication(40L,studentUser);
        assertEquals(StageStatus.APPLICATION_ACCEPTED,record.getStatus());

        record.setId(50L);
        when(records.findById(50L)).thenReturn(Optional.of(record));

        record.setStatus(StageStatus.APPLICATION_ACCEPTED);
        assertThrows(IllegalStateException.class,()->service.assignSupervisor(record.getId(),companyUser,
                new InternshipRecordRequest(null,"Encadrant",null,null,null,null,null,null)));
    }
}
