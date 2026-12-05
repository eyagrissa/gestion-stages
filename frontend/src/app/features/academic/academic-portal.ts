import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { AuthService, UserRole } from '../../core/auth/auth.service';
import { InternshipService, InternshipRecord } from '../../core/internship/internship.service';

interface StudentWithoutStage {
  id: number;
  fullName: string;
  email: string;
  university: string;
  specialization: string;
  studyLevel: string;
  applicationsCount: number;
}

interface SupervisorLoad {
  supervisor: string;
  count: number;
}

interface CompanySummary {
  id: number;
  companyName: string;
  industry: string;
  address: string;
  verified: boolean;
}

interface AcademicOverview {
  totalStudents: number;
  studentsWithStage: number;
  studentsWithoutStageCount: number;
  totalOffers: number;
  totalApplications: number;
  totalCompanies: number;
  verifiedCompanies: number;
  studentsWithoutStage: StudentWithoutStage[];
  supervisorLoads: SupervisorLoad[];
  companies: CompanySummary[];
}

@Component({
  selector: 'app-academic-portal',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './academic-portal.html',
  styleUrl: './academic-portal.scss'
})
export class AcademicPortalComponent implements OnInit {
  private auth = inject(AuthService);
  private internshipService = inject(InternshipService);
  private http = inject(HttpClient);

  records: InternshipRecord[] = [];
  overview: AcademicOverview | null = null;
  selected: InternshipRecord | null = null;
  search = '';
  loading = true;
  error = '';
  message = '';

  supervisorName = '';
  directorDecision = 'Validé';
  juryPresident = '';
  juryReporter = '';
  defenseDate = '';
  defenseLocation = '';
  finalDecision = 'Validé avec mention Très Bien';
  pedagogicalComment = '';

  checklist = {
    ficheRenseignements: true,
    assuranceRc: true,
    lettreAcceptation: true,
    conventionSignee: false
  };

  get role(): UserRole | undefined {
    return this.auth.getCurrentUser()?.role;
  }

  get roleTitle(): string {
    switch (this.role) {
      case 'DEPARTMENT_HEAD': return 'Pilotage Département & Filières';
      case 'SECRETARY': return 'Scolarité, Conventions & Soutenances';
      case 'DIRECTOR': return 'Direction d’Établissement & Partenaires';
      case 'SUPERVISOR': return 'Espace Enseignant & Encadrement';
      default: return 'Pilotage académique';
    }
  }

  get roleEyebrow(): string {
    switch (this.role) {
      case 'DEPARTMENT_HEAD': return 'Chef de département';
      case 'SECRETARY': return 'Secrétariat pédagogique';
      case 'DIRECTOR': return 'Directeur d’établissement';
      case 'SUPERVISOR': return 'Enseignant / Encadrant';
      default: return 'Administration';
    }
  }

  get placementRate(): number {
    if (!this.overview || !this.overview.totalStudents) return 0;
    return Math.round((this.overview.studentsWithStage / this.overview.totalStudents) * 100);
  }

  get canAssignSupervisor(): boolean {
    return this.role === 'DEPARTMENT_HEAD' || this.role === 'ADMIN';
  }

  get canValidateDirector(): boolean {
    return this.role === 'DIRECTOR' || this.role === 'ADMIN';
  }

  get canScheduleDefense(): boolean {
    return this.role === 'SECRETARY' || this.role === 'DEPARTMENT_HEAD' || this.role === 'DIRECTOR' || this.role === 'ADMIN';
  }

  get canFinalize(): boolean {
    return this.role === 'SUPERVISOR' || this.role === 'DIRECTOR' || this.role === 'ADMIN';
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.internshipService.getAdminRecords().subscribe({
      next: list => {
        this.records = list;
        this.loading = false;
      },
      error: e => {
        this.error = e.error?.message || 'Impossible de charger les dossiers de stage.';
        this.loading = false;
      }
    });
    this.http.get<AcademicOverview>('http://localhost:8080/api/academic/overview').subscribe({
      next: ov => (this.overview = ov),
      error: () => {}
    });
  }

  get filteredRecords(): InternshipRecord[] {
    const q = this.search.trim().toLowerCase();
    if (!q) return this.records;
    return this.records.filter(
      r =>
        r.studentName.toLowerCase().includes(q) ||
        r.offerTitle.toLowerCase().includes(q) ||
        (r.academicSupervisor || '').toLowerCase().includes(q) ||
        r.status.toLowerCase().includes(q)
    );
  }

  countByStatus(status: string): number {
    return this.records.filter(r => r.status === status).length;
  }

  get scheduledDefenses(): InternshipRecord[] {
    return this.records
      .filter(r => !!r.defenseDate)
      .sort((a, b) => a.defenseDate.localeCompare(b.defenseDate));
  }

  selectRecord(r: InternshipRecord): void {
    this.selected = r;
    this.supervisorName = r.academicSupervisor || 'Dr. Mehdi Ayari';
    this.directorDecision = r.directorValidation || 'Validé';
    this.juryPresident = r.juryPresident || 'Pr. Nadia Bouazizi';
    this.juryReporter = r.juryReporter || 'Dr. Mehdi Ayari';
    this.defenseDate = r.defenseDate || '';
    this.defenseLocation = r.defenseLocation || 'Amphi A · ISET Sousse';
    this.finalDecision = r.finalDecision || 'Validé avec mention Très Bien';
    this.error = '';
    this.message = '';
  }

  assignSupervisor(): void {
    if (!this.selected || !this.supervisorName.trim()) return;
    this.error = '';
    this.internshipService.assignSupervisor(this.selected.id, { academicSupervisor: this.supervisorName.trim() }).subscribe({
      next: updated => {
        this.selected = updated;
        this.message = 'Encadrant universitaire affecté avec succès.';
        this.load();
      },
      error: e => (this.error = e.error?.message || 'Affectation impossible.')
    });
  }

  validateDirector(): void {
    if (!this.selected || !this.directorDecision.trim()) return;
    this.error = '';
    this.internshipService.directorValidate(this.selected.id, { directorValidation: this.directorDecision.trim() }).subscribe({
      next: updated => {
        this.selected = updated;
        this.message = 'Validation direction enregistrée.';
        this.load();
      },
      error: e => (this.error = e.error?.message || 'Validation impossible.')
    });
  }

  scheduleDefense(): void {
    if (!this.selected || !this.defenseDate || !this.defenseLocation.trim()) {
      this.error = 'Veuillez saisir une date et un lieu de soutenance.';
      return;
    }
    this.error = '';
    this.internshipService
      .scheduleDefense(this.selected.id, {
        juryPresident: this.juryPresident.trim(),
        juryReporter: this.juryReporter.trim(),
        defenseDate: this.defenseDate,
        defenseLocation: this.defenseLocation.trim()
      })
      .subscribe({
        next: updated => {
          this.selected = updated;
          this.message = 'Soutenance planifiée et calendrier mis à jour.';
          this.load();
        },
        error: e => (this.error = e.error?.message || 'Planification impossible.')
      });
  }

  finalizeStage(): void {
    if (!this.selected || !this.finalDecision.trim()) return;
    this.error = '';
    this.internshipService.finalize(this.selected.id, { finalDecision: this.finalDecision.trim() }).subscribe({
      next: updated => {
        this.selected = updated;
        this.message = 'Décision finale enregistrée.';
        this.load();
      },
      error: e => (this.error = e.error?.message || 'Finalisation impossible.')
    });
  }

  saveComment(): void {
    if (!this.pedagogicalComment.trim()) return;
    this.message = 'Note de suivi pédagogique enregistrée pour ' + (this.selected?.studentName || 'l’étudiant') + '.';
    this.pedagogicalComment = '';
  }
}
