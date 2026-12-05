import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { InternshipService, InternshipRecord } from '../../../../core/internship/internship.service';

@Component({
  selector: 'app-student-internship',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './internship.html',
  styleUrl: './internship.scss'
})
export class StudentInternship implements OnInit {
  private service = inject(InternshipService);
  private http = inject(HttpClient);

  record: InternshipRecord | null = null;
  studentInformation = '';
  loading = true;
  uploadingDoc = false;
  uploadedStageDoc = '';
  error = '';
  message = '';

  ngOnInit() {
    this.load();
  }

  load() {
    this.loading = true;
    this.service.getMyRecord().subscribe({
      next: r => {
        this.record = r;
        this.studentInformation = r.studentInformation || '';
        this.loading = false;
      },
      error: e => {
        this.error =
          e.status === 404
            ? 'Aucun dossier de stage n’est encore créé. Acceptez d’abord une candidature retenue.'
            : e.error?.message || 'Impossible de charger le dossier.';
        this.loading = false;
      }
    });
  }

  save() {
    if (!this.record) return;
    this.error = '';
    this.message = '';
    this.service.studentInformation(this.record.id, { studentInformation: this.studentInformation }).subscribe({
      next: r => {
        this.record = r;
        this.message = 'Informations du stage enregistrées.';
      },
      error: e => (this.error = e.error?.message || 'Impossible d’enregistrer les informations.')
    });
  }

  uploadStageDocument(event: Event, category: 'stage' | 'soutenance') {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    this.error = '';
    this.message = '';
    if (!file) return;

    const lower = file.name.toLowerCase();
    if (!lower.endsWith('.pdf') && !lower.endsWith('.doc') && !lower.endsWith('.docx')) {
      this.error = 'Format accepté : PDF ou Word (.doc, .docx).';
      input.value = '';
      return;
    }

    const formData = new FormData();
    formData.append('file', file);
    this.uploadingDoc = true;

    this.http.post<{ documentId: string }>(`http://localhost:8080/api/documents/upload/${category}`, formData).subscribe({
      next: res => {
        this.uploadingDoc = false;
        this.uploadedStageDoc = res.documentId;
        this.message = `Document ${category === 'stage' ? 'de stage' : 'de soutenance'} déposé avec succès (${file.name}).`;
        input.value = '';
      },
      error: e => {
        this.uploadingDoc = false;
        this.error = e.error?.message || 'Impossible de déposer le document.';
        input.value = '';
      }
    });
  }
}
