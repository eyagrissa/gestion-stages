import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.scss'
})
export class ForgotPassword {
  private auth = inject(AuthService);
  private router = inject(Router);

  step: 'request' | 'reset' = 'request';
  email = '';
  otp = '';
  newPassword = '';
  confirmPassword = '';
  loading = false;
  error = '';
  success = '';

  sendCode(): void {
    this.error = '';
    this.success = '';
    const cleanEmail = this.email.trim().toLowerCase();
    if (!cleanEmail || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cleanEmail)) {
      this.error = 'Veuillez saisir une adresse email valide.';
      return;
    }
    this.loading = true;
    this.auth.forgotPassword(cleanEmail).subscribe({
      next: res => {
        this.loading = false;
        this.email = cleanEmail;
        this.success = res.message;
        this.step = 'reset';
      },
      error: err => {
        this.loading = false;
        this.error = err.error?.message || 'Impossible d’envoyer le code pour le moment.';
      }
    });
  }

  reset(): void {
    this.error = '';
    this.success = '';
    if (!/^\d{6}$/.test(this.otp)) {
      this.error = 'Saisissez le code à 6 chiffres.';
      return;
    }
    if (this.newPassword.length < 8) {
      this.error = 'Le nouveau mot de passe doit contenir au moins 8 caractères.';
      return;
    }
    if (this.newPassword !== this.confirmPassword) {
      this.error = 'Les mots de passe ne correspondent pas.';
      return;
    }
    this.loading = true;
    this.auth.resetPassword({ email: this.email, otp: this.otp, newPassword: this.newPassword }).subscribe({
      next: res => {
        this.loading = false;
        this.success = res.message;
        setTimeout(() => this.router.navigate(['/login']), 900);
      },
      error: err => {
        this.loading = false;
        this.error = err.error?.message || 'Impossible de réinitialiser le mot de passe.';
      }
    });
  }
}
