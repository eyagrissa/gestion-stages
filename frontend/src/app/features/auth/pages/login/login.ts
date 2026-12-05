import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/auth/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  showPassword = false;

  errorMessage = '';
  successMessage = '';
  isLoading = false;

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.email.trim() || !this.password) {
      this.errorMessage = 'Veuillez remplir tous les champs.';
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.errorMessage = 'Veuillez saisir une adresse email valide.';
      return;
    }

    this.isLoading = true;

    this.authService
      .login({
        email: this.email.trim().toLowerCase(),
        password: this.password
      })
      .subscribe({
        next: response => {
          this.isLoading = false;
          switch (response.role) {
            case 'STUDENT':
              this.router.navigate(['/student/dashboard']);
              break;
            case 'COMPANY':
              this.router.navigate(['/company/dashboard']);
              break;
            case 'ADMIN':
              this.router.navigate(['/admin']);
              break;
            case 'DEPARTMENT_HEAD':
            case 'SECRETARY':
            case 'DIRECTOR':
            case 'SUPERVISOR':
              this.router.navigate(['/academic']);
              break;
            default:
              this.authService.logout();
              this.errorMessage = 'Rôle utilisateur non reconnu.';
              break;
          }
        },
        error: error => {
          this.isLoading = false;
          if (error.status === 0) {
            this.errorMessage = 'Serveur backend inaccessible sur http://localhost:8080. Démarrez le backend Spring Boot.';
            return;
          }
          const msg: string = error.error?.message || '';
          if (error.status === 403 && msg.toLowerCase().includes('vérifiée')) {
            sessionStorage.setItem('stagia_pending_email', this.email.trim().toLowerCase());
            this.router.navigate(['/verify-email'], {
              queryParams: { email: this.email.trim().toLowerCase() }
            });
            return;
          }
          this.errorMessage = msg || 'Email ou mot de passe incorrect.';
        }
      });
  }
}
