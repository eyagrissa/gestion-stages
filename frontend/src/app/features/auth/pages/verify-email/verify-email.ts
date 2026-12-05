import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';

@Component({
  selector: 'app-verify-email', standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './verify-email.html', styleUrl: './verify-email.scss'
})
export class VerifyEmail implements OnInit, OnDestroy {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private auth = inject(AuthService);
  email = '';
  otp = '';
  loading = false;
  resending = false;
  countdown = 60;
  timer: ReturnType<typeof setInterval> | null = null;
  error = '';
  success = '';
  devOtp = '';

  ngOnInit(): void {
    this.email = (this.route.snapshot.queryParamMap.get('email') || sessionStorage.getItem('stagia_pending_email') || '').trim().toLowerCase();
    this.loadStatus();
  }

  ngOnDestroy(): void { if (this.timer) clearInterval(this.timer); }

  get maskedEmail(): string {
    const [name, domain] = this.email.split('@');
    if (!name || !domain) return this.email;
    return `${name.slice(0, 2)}${'*'.repeat(Math.max(2, name.length - 2))}@${domain}`;
  }

  loadStatus(): void {
    if (!this.email) { this.error = 'Adresse email introuvable. Recommencez l’inscription.'; return; }
    this.auth.getVerificationStatus(this.email).subscribe({
      next: status => {
        if (status.emailVerified) { this.success = 'Votre adresse email est déjà vérifiée.'; }
        this.startCountdown(status.resendAvailableInSeconds || 60);
      },
      error: () => this.startCountdown(60)
    });
    this.auth.getDevOtp(this.email).subscribe({
      next: res => { this.devOtp = res.devOtp; },
      error: () => { this.devOtp = ''; }
    });
  }

  startCountdown(seconds: number): void {
    if (this.timer) clearInterval(this.timer);
    this.countdown = Math.max(0, seconds);
    if (this.countdown <= 0) return;
    this.timer = setInterval(() => {
      this.countdown--;
      if (this.countdown <= 0 && this.timer) { clearInterval(this.timer); this.timer = null; }
    }, 1000);
  }

  onOtpInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.otp = input.value.replace(/\D/g, '').slice(0, 6);
  }

  onPaste(event: ClipboardEvent): void {
    event.preventDefault();
    const pasted = event.clipboardData?.getData('text') || '';
    this.otp = pasted.replace(/\D/g, '').slice(0, 6);
  }

  verify(): void {
    this.error = ''; this.success = '';
    if (!/^\d{6}$/.test(this.otp)) { this.error = 'Saisissez exactement 6 chiffres.'; return; }
    this.loading = true;
    this.auth.verifyEmail({ email: this.email, otp: this.otp }).subscribe({
      next: response => {
        this.loading = false; this.success = response.message;
        sessionStorage.removeItem('stagia_pending_email');
        setTimeout(() => this.router.navigate(['/login']), 900);
      },
      error: error => { this.loading = false; this.error = this.errorMessage(error); }
    });
  }

  resend(): void {
    if (this.countdown > 0) return;
    this.error = ''; this.success = ''; this.resending = true;
    this.auth.resendOtp({ email: this.email }).subscribe({
      next: response => {
        this.resending = false;
        this.success = response.message;
        this.otp = '';
        this.startCountdown(60);
        this.auth.getDevOtp(this.email).subscribe({
          next: res => { this.devOtp = res.devOtp; },
          error: () => { this.devOtp = ''; }
        });
      },
      error: error => { this.resending = false; const message = this.errorMessage(error); this.error = message; const seconds = error.error?.resendAvailableInSeconds; if (typeof seconds === 'number') this.startCountdown(seconds); }
    });
  }

  private errorMessage(error: any): string {
    return error.error?.message || (error.status === 0 ? 'Erreur réseau. Vérifiez votre connexion.' : 'Impossible de traiter la demande.')
  }
}
