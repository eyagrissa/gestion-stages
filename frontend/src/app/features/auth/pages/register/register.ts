import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, RegistrationRole } from '../../../../core/auth/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class Register {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  role: RegistrationRole = 'STUDENT';
  companyName = '';
  firstName = '';
  lastName = '';
  email = '';
  password = '';
  confirmPassword = '';

  showPassword = false;
  isLoading = false;
  errorMessage = '';
  successMessage = '';

  get passwordStrength(): { label: string; level: 'weak' | 'medium' | 'strong'; pct: number } {
    const p = this.password || '';
    if (!p) return { label: '', level: 'weak', pct: 0 };
    let score = 0;
    if (p.length >= 8) score++;
    if (/[A-Z]/.test(p) && /[a-z]/.test(p)) score++;
    if (/\d/.test(p)) score++;
    if (/[^A-Za-z0-9]/.test(p)) score++;
    if (score <= 1) return { label: 'Faible', level: 'weak', pct: 33 };
    if (score <= 3) return { label: 'Moyen', level: 'medium', pct: 66 };
    return { label: 'Robuste', level: 'strong', pct: 100 };
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.firstName.trim() || !this.lastName.trim() || !this.email.trim() || !this.password || !this.confirmPassword) {
      this.errorMessage = 'Veuillez remplir tous les champs obligatoires.';
      return;
    }

    if (this.role === 'COMPANY' && !this.companyName.trim()) {
      this.errorMessage = 'Le nom de l’entreprise est obligatoire.';
      return;
    }

    const cleanEmail = this.email.trim().toLowerCase();
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cleanEmail)) {
      this.errorMessage = 'Veuillez saisir une adresse email valide.';
      return;
    }

    if (this.password.length < 8) {
      this.errorMessage = 'Le mot de passe doit contenir au moins 8 caractères.';
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.errorMessage = 'Les mots de passe ne correspondent pas.';
      return;
    }

    this.isLoading = true;

    this.authService
      .register({
        fullName: `${this.firstName.trim()} ${this.lastName.trim()}`,
        email: cleanEmail,
        password: this.password,
        role: this.role,
        companyName: this.role === 'COMPANY' ? this.companyName.trim() : undefined
      })
      .subscribe({
        next: () => {
          this.isLoading = false;
          this.successMessage = 'Compte créé. Redirection vers la vérification email…';
          sessionStorage.setItem('stagia_pending_email', cleanEmail);
          setTimeout(() => {
            this.router.navigate(['/verify-email'], { queryParams: { email: cleanEmail } });
          }, 350);
        },
        error: error => {
          this.isLoading = false;
          if (error.status === 0) {
            this.errorMessage = 'Serveur backend inaccessible sur http://localhost:8080. Démarrez le backend Spring Boot.';
            return;
          }
          this.errorMessage =
            error.error?.message || error.error?.error || 'Une erreur est survenue lors de la création du compte.';
        }
      });
  }
}
