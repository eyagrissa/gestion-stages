import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApplicationService, InternshipApplication, ApplicationStatus } from '../../../../core/application/application.service';

@Component({
  selector: 'app-company-applications',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './applications.html',
  styleUrl: './applications.scss',
})
export class Applications implements OnInit {
  private service = inject(ApplicationService);
  items: InternshipApplication[] = [];
  filtered: InternshipApplication[] = [];
  search = '';
  status = '';
  loading = true;
  error = '';
  message = '';

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.service.getCompanyApplications().subscribe({
      next: (d) => {
        this.items = d;
        this.applyFilters();
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les candidatures reçues.';
        this.loading = false;
      },
    });
  }

  applyFilters() {
    const s = this.search.toLowerCase();
    this.filtered = this.items.filter(
      (i) =>
        (!this.status || i.status === this.status) &&
        (!s ||
          i.studentName.toLowerCase().includes(s) ||
          i.offerTitle.toLowerCase().includes(s) ||
          i.studentEmail.toLowerCase().includes(s))
    );
  }

  downloadCv(item: InternshipApplication): void {
    if (!item.cvUrl) {
      this.error = 'Aucun CV n’est associé à cette candidature.';
      return;
    }

    this.error = '';

    this.service.downloadCv(item.cvUrl).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const link = document.createElement('a');

        link.href = url;
        link.download = `CV-${item.studentName.replace(/[^a-zA-Z0-9_-]/g, '_')}.pdf`;

        document.body.appendChild(link);
        link.click();
        link.remove();

        URL.revokeObjectURL(url);
      },
      error: () => {
        this.error = 'Téléchargement impossible : accès refusé ou CV introuvable.';
      }
    });
  }


  setStatus(item: InternshipApplication, status: ApplicationStatus) {
    this.error = '';
    this.message = '';
    this.service.updateStatus(item.id, status).subscribe({
      next: () => {
        this.message =
          status === 'ACCEPTED'
            ? 'Candidature acceptée.'
            : 'Candidature refusée.';
        this.load();
      },
      error: (e) =>
        (this.error = e.error?.message || 'Modification du statut impossible.'),
    });
  }
}
