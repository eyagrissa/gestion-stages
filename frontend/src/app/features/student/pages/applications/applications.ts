import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ApplicationService, InternshipApplication } from '../../../../core/application/application.service';
import { InternshipService } from '../../../../core/internship/internship.service';

@Component({
  selector: 'app-student-applications',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './applications.html',
  styleUrl: './applications.scss'
})
export class StudentApplicationsComponent implements OnInit {
  private applications = inject(ApplicationService);
  private internshipService = inject(InternshipService);
  private router = inject(Router);

  items: InternshipApplication[] = [];
  loading = true;
  creatingStageId: number | null = null;
  error = '';
  message = '';

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.applications.getMyApplications().subscribe({
      next: d => {
        this.items = d;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les candidatures.';
        this.loading = false;
      }
    });
  }

  withdraw(item: InternshipApplication) {
    if (!confirm('Retirer cette candidature ?')) return;
    this.error = '';
    this.message = '';
    this.applications.withdraw(item.id).subscribe({
      next: () => {
        this.message = 'Candidature retirée.';
        this.load();
      },
      error: e => (this.error = e.error?.message || 'Retrait impossible.')
    });
  }

  startInternship(item: InternshipApplication) {
    this.error = '';
    this.message = '';
    this.creatingStageId = item.id;
    this.internshipService.create(item.id).subscribe({
      next: () => {
        this.creatingStageId = null;
        this.router.navigate(['/student/internship']);
      },
      error: e => {
        this.creatingStageId = null;
        if (e.status === 409 || (e.error?.message || '').toLowerCase().includes('existe')) {
          this.router.navigate(['/student/internship']);
          return;
        }
        this.error = e.error?.message || 'Impossible de créer le dossier de stage.';
      }
    });
  }

  canWithdraw(item: InternshipApplication) {
    return item.status === 'PENDING' || item.status === 'REVIEWING';
  }
}
