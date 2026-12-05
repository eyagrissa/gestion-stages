package tn.gestionstages.backend.controller;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.gestionstages.backend.dto.InternshipRecordRequest;
import tn.gestionstages.backend.dto.InternshipRecordResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.enums.Role;
import tn.gestionstages.backend.service.InternshipRecordService;

@RestController
@RequestMapping("/api/internships")
public class InternshipRecordController {
    private final InternshipRecordService service;

    public InternshipRecordController(InternshipRecordService service){
        this.service=service;
    }

    @PostMapping("/from-application/{applicationId}")
    public InternshipRecordResponse create(@PathVariable Long applicationId,@AuthenticationPrincipal AppUser user){
        return InternshipRecordResponse.from(service.createFromAcceptedApplication(applicationId,user));
    }

    @GetMapping("/me")
    public InternshipRecordResponse myRecord(@AuthenticationPrincipal AppUser user){
        return InternshipRecordResponse.from(service.getMyRecord(user));
    }

    @PatchMapping("/{id}/student-information")
    public InternshipRecordResponse studentInformation(@PathVariable Long id,@AuthenticationPrincipal AppUser user,@Valid @RequestBody InternshipRecordRequest request){
        return InternshipRecordResponse.from(service.updateStudentInformation(id,user,request));
    }

    @PatchMapping("/{id}/supervisor")
    public InternshipRecordResponse supervisor(@PathVariable Long id,@AuthenticationPrincipal AppUser user,@Valid @RequestBody InternshipRecordRequest request){
        return InternshipRecordResponse.from(service.assignSupervisor(id,user,request));
    }

    @PatchMapping("/{id}/director-validation")
    public InternshipRecordResponse directorValidation(@PathVariable Long id,@AuthenticationPrincipal AppUser user,@Valid @RequestBody InternshipRecordRequest request){
        return InternshipRecordResponse.from(service.directorValidate(id,user,request));
    }

    @PatchMapping("/{id}/defense")
    public InternshipRecordResponse defense(@PathVariable Long id,@AuthenticationPrincipal AppUser user,@Valid @RequestBody InternshipRecordRequest request){
        return InternshipRecordResponse.from(service.scheduleDefense(id,user,request));
    }

    @PatchMapping("/{id}/finalize")
    public InternshipRecordResponse finalize(@PathVariable Long id,@AuthenticationPrincipal AppUser user,@Valid @RequestBody InternshipRecordRequest request){
        return InternshipRecordResponse.from(service.finalize(id,user,request));
    }

    @GetMapping("/company")
    public List<InternshipRecordResponse> companyRecords(@AuthenticationPrincipal AppUser user){
        if(user.getRole()!=Role.COMPANY) throw new AccessDeniedException("Réservé aux entreprises");
        return service.getCompanyRecords(user).stream().map(InternshipRecordResponse::from).toList();
    }

    @GetMapping("/admin")
    public List<InternshipRecordResponse> allRecords(@AuthenticationPrincipal AppUser user){
        if(user.getRole()!=Role.ADMIN
                && user.getRole()!=Role.DEPARTMENT_HEAD
                && user.getRole()!=Role.SECRETARY
                && user.getRole()!=Role.DIRECTOR
                && user.getRole()!=Role.SUPERVISOR) {
            throw new AccessDeniedException("Réservé à l'administration et au corps académique");
        }
        return service.getAllRecords().stream().map(InternshipRecordResponse::from).toList();
    }
}
