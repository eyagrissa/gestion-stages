import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  AdminService,
  AdminDashboard,
  AdminUser,
  AdminCompany,
  AdminOffer,
  AdminApplication
} from '../../core/services/admin.service';
import { InternshipService, InternshipRecord } from '../../core/internship/internship.service';

@Component({
  selector: 'app-administration',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './administration.html',
  styleUrl: './administration.scss'
})
export class AdministrationComponent implements OnInit {
  private service = inject(AdminService);
  private internshipService = inject(InternshipService);

  dashboard: AdminDashboard | null = null;
  users: AdminUser[] = [];
  companies: AdminCompany[] = [];
  offers: AdminOffer[] = [];
  applications: AdminApplication[] = [];
  stages: InternshipRecord[] = [];
  tab = 'dashboard';
  search = '';
  loading = true;
  error = '';
  message = '';
  todayIso = new Date().toISOString().slice(0, 10);

  selectedStage: InternshipRecord | null = null;
  supervisorName = '';
  directorDecision = 'Validé';
  juryPresident = '';
  juryReporter = '';
  defenseDate = '';
  defenseLocation = '';
  finalDecision = 'Validé avec mention';

  ngOnInit() {
    this.loadDashboard();
    this.loadAll();
  }

  loadDashboard() {
    this.service.getDashboard().subscribe({
      next: d => (this.dashboard = d),
      error: () => (this.error = 'Impossible de charger le dashboard.')
    });
  }

  loadAll() {
    this.loading = true;
    this.service.getUsers().subscribe({
      next: d => {
        this.users = d;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les données administratives.';
        this.loading = false;
      }
    });
    this.service.getCompanies().subscribe({
      next: d => (this.companies = d),
      error: () => (this.error = 'Impossible de charger les entreprises.')
    });
    this.service.getOffers().subscribe({
      next: d => (this.offers = d),
      error: () => (this.error = 'Impossible de charger les offres.')
    });
    this.service.getApplications().subscribe({
      next: d => (this.applications = d),
      error: () => (this.error = 'Impossible de charger les candidatures.')
    });
    this.internshipService.getAdminRecords().subscribe({
      next: d => (this.stages = d),
      error: () => (this.error = 'Impossible de charger les dossiers de stage.')
    });
  }

  filteredUsers() {
    const s = this.search.toLowerCase();
    return this.users.filter(
      u => u.fullName.toLowerCase().includes(s) || u.email.toLowerCase().includes(s) || u.role.toLowerCase().includes(s)
    );
  }

  filteredCompanies() {
    const s = this.search.toLowerCase();
    return this.companies.filter(
      c => c.companyName.toLowerCase().includes(s) || c.industry?.toLowerCase().includes(s)
    );
  }

  isOfferExpired(o: AdminOffer): boolean {
    return Boolean(o.applicationDeadline && o.applicationDeadline < this.todayIso);
  }

  toggleUser(u: AdminUser) {
    const op = u.enabled ? this.service.disableUser(u.id) : this.service.enableUser(u.id);
    op.subscribe({
      next: () => {
        this.message = 'Utilisateur mis à jour.';
        this.loadAll();
        this.loadDashboard();
      },
      error: e => (this.error = e.error?.message || 'Action utilisateur impossible.')
    });
  }

  toggleCompany(c: AdminCompany) {
    const op = c.verified ? this.service.unverifyCompany(c.id) : this.service.verifyCompany(c.id);
    op.subscribe({
      next: () => {
        this.message = 'Statut entreprise mis à jour.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Action entreprise impossible.')
    });
  }

  toggleOffer(o: AdminOffer) {
    this.service.publishOffer(o.id, !o.published).subscribe({
      next: () => {
        this.message = 'Statut de l’offre mis à jour.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Action offre impossible.')
    });
  }

  deleteOffer(o: AdminOffer) {
    if (!confirm(`Supprimer définitivement l’offre « ${o.title} » ?`)) return;
    this.service.deleteOffer(o.id).subscribe({
      next: () => {
        this.message = 'Offre supprimée.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Suppression impossible.')
    });
  }

  manageStage(s: InternshipRecord) {
    this.selectedStage = s;
    this.supervisorName = s.academicSupervisor || '';
    this.directorDecision = s.directorValidation || 'Validé';
    this.juryPresident = s.juryPresident || '';
    this.juryReporter = s.juryReporter || '';
    this.defenseDate = s.defenseDate || '';
    this.defenseLocation = s.defenseLocation || '';
    this.finalDecision = s.finalDecision || 'Validé avec mention';
    this.error = '';
    this.message = '';
  }

  assignSupervisor() {
    if (!this.selectedStage || !this.supervisorName.trim()) return;
    this.internshipService.assignSupervisor(this.selectedStage.id, { academicSupervisor: this.supervisorName.trim() }).subscribe({
      next: updated => {
        this.selectedStage = updated;
        this.message = 'Encadrant affecté.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Affectation impossible.')
    });
  }

  validateDirector() {
    if (!this.selectedStage || !this.directorDecision.trim()) return;
    this.internshipService.directorValidate(this.selectedStage.id, { directorValidation: this.directorDecision.trim() }).subscribe({
      next: updated => {
        this.selectedStage = updated;
        this.message = 'Validation direction enregistrée.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Validation impossible.')
    });
  }

  scheduleDefense() {
    if (!this.selectedStage || !this.defenseDate || !this.defenseLocation.trim()) return;
    this.internshipService
      .scheduleDefense(this.selectedStage.id, {
        juryPresident: this.juryPresident.trim(),
        juryReporter: this.juryReporter.trim(),
        defenseDate: this.defenseDate,
        defenseLocation: this.defenseLocation.trim()
      })
      .subscribe({
        next: updated => {
          this.selectedStage = updated;
          this.message = 'Soutenance planifiée.';
          this.loadAll();
        },
        error: e => (this.error = e.error?.message || 'Planification impossible.')
      });
  }

  finalizeStage() {
    if (!this.selectedStage || !this.finalDecision.trim()) return;
    this.internshipService.finalize(this.selectedStage.id, { finalDecision: this.finalDecision.trim() }).subscribe({
      next: updated => {
        this.selectedStage = updated;
        this.message = 'Dossier finalisé.';
        this.loadAll();
      },
      error: e => (this.error = e.error?.message || 'Finalisation impossible.')
    });
  }
}
