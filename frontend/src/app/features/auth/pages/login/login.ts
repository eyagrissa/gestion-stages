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

    if (!this.email || !this.password) {
      this.errorMessage = 'Veuillez remplir tous les champs.';
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email)) {
      this.errorMessage = 'Veuillez saisir une adresse email valide.';
      return;
    }

    this.isLoading = true;

    this.authService.login({
      email: this.email.trim().toLowerCase(),
      password: this.password
    }).subscribe({
      next: (response) => {
        this.isLoading = false;

        switch (response.role) {
          case 'STUDENT':
            this.successMessage = 'Connexion étudiant réussie !';
            this.router.navigate(['/student/profile']);
            break;

          case 'COMPANY':
            this.successMessage = 'Connexion entreprise réussie !';
            this.router.navigate(['/company/offers']);
            break;

          case 'ADMIN':
            this.successMessage = 'Connexion administrateur réussie !';
            this.router.navigate(['/admin']);
            break;

          default:
            this.authService.logout();
            this.errorMessage = 'Rôle utilisateur non reconnu.';
            break;
        }
      },
      error: (error) => {
        this.isLoading = false;
        if (error.status === 403) {
          sessionStorage.setItem('stagia_pending_email', this.email.trim().toLowerCase());
          this.router.navigate(['/verify-email'], { queryParams: { email: this.email.trim().toLowerCase() } });
          return;
        }
        this.errorMessage =
          error.error?.message || 'Email ou mot de passe incorrect.';
      }
    });
  }
}
