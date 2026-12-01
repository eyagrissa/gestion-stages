import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/auth.service';

export type ApplicationStatus = 'PENDING' | 'REVIEWING' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';

export interface InternshipApplication {
  id: number;
  offerId: number;
  offerTitle: string;
  studentId: number;
  studentName: string;
  studentEmail: string;
  university: string;
  specialization: string;
  studyLevel: string;
  coverLetter: string;
  cvUrl: string;
  status: ApplicationStatus;
  appliedAt: string;
  updatedAt: string;
}

@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private http = inject(HttpClient);
  private authService = inject(AuthService);
  private readonly apiUrl = 'http://localhost:8080/api/applications';

  apply(offerId: number, coverLetter: string): Observable<InternshipApplication> {
    return this.http.post<InternshipApplication>(`${this.apiUrl}/${offerId}`, {
      coverLetter: coverLetter || ''
    });
  }

  getMyApplications(): Observable<InternshipApplication[]> {
    return this.http.get<InternshipApplication[]>(`${this.apiUrl}/my`);
  }

  withdraw(id: number): Observable<InternshipApplication> {
    return this.http.patch<InternshipApplication>(`${this.apiUrl}/${id}/withdraw`, {});
  }

  getCompanyApplications(): Observable<InternshipApplication[]> {
    return this.http.get<InternshipApplication[]>(`${this.apiUrl}/company`);
  }

  downloadCv(documentId: string): Observable<Blob> {
    const parts = documentId.split('/');

    if (
      parts.length !== 3 ||
      parts[0] !== 'cv' ||
      !/^\\d+$/.test(parts[1]) ||
      !/^[0-9a-fA-F-]{36}\\.pdf$/.test(parts[2])
    ) {
      throw new Error('Identifiant de CV invalide.');
    }

    const url = `http://localhost:8080/api/documents/download/${parts.map(encodeURIComponent).join('/')}`;
    const token = this.authService.getToken();

    return this.http.get(url, {
      headers: new HttpHeaders({
        Authorization: `Bearer ${token ?? ''}`
      }),
      responseType: 'blob'
    });
  }

  getOfferApplications(offerId: number): Observable<InternshipApplication[]> {
    return this.http.get<InternshipApplication[]>(`${this.apiUrl}/offer/${offerId}`);
  }

  updateStatus(id: number, status: ApplicationStatus): Observable<InternshipApplication> {
    return this.http.patch<InternshipApplication>(`${this.apiUrl}/${id}/status`, null, {
      params: { status }
    });
  }
}
