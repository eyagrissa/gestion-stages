import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export type UserRole =
  | 'STUDENT'
  | 'COMPANY'
  | 'ADMIN'
  | 'DEPARTMENT_HEAD'
  | 'SECRETARY'
  | 'DIRECTOR'
  | 'SUPERVISOR';
export type RegistrationRole = 'STUDENT' | 'COMPANY';

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  role: RegistrationRole;
  companyName?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface UserResponse {
  id: number;
  fullName: string;
  email: string;
  role: UserRole;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  userId: number;
  fullName: string;
  email: string;
  role: UserRole;
}

export interface VerifyEmailRequest { email: string; otp: string; }
export interface ResendOtpRequest { email: string; }
export interface AuthMessageResponse { message: string; emailVerified: boolean; }
export interface VerificationStatusResponse { exists: boolean; emailVerified: boolean; resendAvailableInSeconds: number; }

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/auth';

  private readonly tokenKey = 'stagia_token';
  private readonly userKey = 'stagia_user';

  register(request: RegisterRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(
      `${this.apiUrl}/register`,
      request
    );
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/login`,
      request
    ).pipe(
      tap(response => {
        sessionStorage.setItem(this.tokenKey, response.token);

        sessionStorage.setItem(
          this.userKey,
          JSON.stringify({
            userId: response.userId,
            fullName: response.fullName,
            email: response.email,
            role: response.role
          })
        );
      })
    );
  }

  verifyEmail(request: VerifyEmailRequest): Observable<AuthMessageResponse> {
    return this.http.post<AuthMessageResponse>(`${this.apiUrl}/verify-email`, request);
  }

  resendOtp(request: ResendOtpRequest): Observable<AuthMessageResponse> {
    return this.http.post<AuthMessageResponse>(`${this.apiUrl}/resend-otp`, request);
  }

  getVerificationStatus(email: string): Observable<VerificationStatusResponse> {
    return this.http.get<VerificationStatusResponse>(`${this.apiUrl}/verification-status`, { params: { email } });
  }

  forgotPassword(email: string): Observable<AuthMessageResponse> {
    return this.http.post<AuthMessageResponse>(`${this.apiUrl}/forgot-password`, { email });
  }

  resetPassword(payload: { email: string; otp: string; newPassword: string }): Observable<AuthMessageResponse> {
    return this.http.post<AuthMessageResponse>(`${this.apiUrl}/reset-password`, payload);
  }

  getDevOtp(email: string): Observable<{ devOtp: string }> {
    return this.http.get<{ devOtp: string }>(`${this.apiUrl}/dev-otp`, { params: { email } });
  }

  getToken(): string | null {
    return sessionStorage.getItem(this.tokenKey);
  }

  private cachedRaw: string | null = null;
  private cachedUser: Omit<AuthResponse, 'token' | 'tokenType'> | null = null;

  getCurrentUser(): Omit<AuthResponse, 'token' | 'tokenType'> | null {
    const raw = sessionStorage.getItem(this.userKey);
    if (raw !== this.cachedRaw) {
      this.cachedRaw = raw;
      this.cachedUser = raw ? JSON.parse(raw) : null;
    }
    return this.cachedUser;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  logout(): void {
    sessionStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.userKey);
  }
}
