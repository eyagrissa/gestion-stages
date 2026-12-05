import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface InternshipOfferRequest {
  title: string;
  description: string;
  domain: string;
  location: string;
  internshipType: string;
  duration: string;
  startDate: string;
  applicationDeadline: string;
  requiredSkills: string;
}

export interface InternshipOfferResponse
  extends InternshipOfferRequest {
  id: number;
  companyId: number;
  companyName: string;
  published: boolean;
  externalUrl?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface OfferPage {
  content: InternshipOfferResponse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({
  providedIn: 'root'
})
export class InternshipOfferService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api/offers';

  getMyOffers(): Observable<InternshipOfferResponse[]> {
    return this.http.get<InternshipOfferResponse[]>(
      `${this.apiUrl}/my`
    );
  }

  getOffer(id: number): Observable<InternshipOfferResponse> {
    return this.http.get<InternshipOfferResponse>(
      `${this.apiUrl}/${id}`
    );
  }

  createOffer(
    request: InternshipOfferRequest
  ): Observable<InternshipOfferResponse> {
    return this.http.post<InternshipOfferResponse>(
      this.apiUrl,
      request
    );
  }

  updateOffer(
    id: number,
    request: InternshipOfferRequest
  ): Observable<InternshipOfferResponse> {
    return this.http.put<InternshipOfferResponse>(
      `${this.apiUrl}/${id}`,
      request
    );
  }

  publishOffer(
    id: number,
    published: boolean
  ): Observable<InternshipOfferResponse> {
    return this.http.patch<InternshipOfferResponse>(
      `${this.apiUrl}/${id}/publish`,
      null,
      { params: { published: String(published) } }
    );
  }

  deleteOffer(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }

  getPublishedOffers(): Observable<InternshipOfferResponse[]> {
    return this.http.get<InternshipOfferResponse[]>(this.apiUrl);
  }

  searchOffers(filters: {
    keyword?: string;
    company?: string;
    location?: string;
    internshipType?: string;
    domain?: string;
    duration?: string;
    sort?: string;
    page?: number;
  }): Observable<OfferPage> {
    const params: Record<string, string> = {
      page: String(filters.page ?? 0),
      size: '12'
    };
    if (filters.keyword) params['keyword'] = filters.keyword;
    if (filters.company) params['company'] = filters.company;
    if (filters.location) params['location'] = filters.location;
    if (filters.internshipType) params['internshipType'] = filters.internshipType;
    if (filters.domain) params['domain'] = filters.domain;
    if (filters.duration) params['duration'] = filters.duration;
    if (filters.sort) params['sort'] = filters.sort;

    return this.http.get<OfferPage>(`${this.apiUrl}/search`, { params });
  }
}
