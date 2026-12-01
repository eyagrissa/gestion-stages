import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import {
  AuthService,
  RegistrationRole
} from '../../../../core/auth/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss'
})
export class Register {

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

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onSubmit(): void {

    this.errorMessage = '';
    this.successMessage = '';

    if (
      !this.firstName.trim() ||
      !this.lastName.trim() ||
      !this.email.trim() ||
      !this.password ||
      !this.confirmPassword
    ) {
      this.errorMessage = 'Veuillez remplir tous les champs.';
      return;
    }

    if (this.role === 'COMPANY' && !this.companyName.trim()) {
      this.errorMessage = "Le nom de l'entreprise est obligatoire.";
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email)) {
      this.errorMessage = 'Adresse email invalide.';
      return;
    }

    if (this.password.length < 8) {
      this.errorMessage =
        'Le mot de passe doit contenir au moins 8 caractères.';
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.errorMessage =
        'Les mots de passe ne correspondent pas.';
      return;
    }

    this.isLoading = true;

    const request = {
      fullName: `${this.firstName.trim()} ${this.lastName.trim()}`,
      email: this.email.trim().toLowerCase(),
      password: this.password,
      role: this.role,
      companyName: this.role === 'COMPANY' ? this.companyName.trim() : undefined
    };

    this.authService.register(request).subscribe({
      next: () => {
        this.isLoading = false;
        this.successMessage = 'Compte créé. Vérifiez votre adresse email.';
        sessionStorage.setItem('stagia_pending_email', this.email.trim().toLowerCase());
        setTimeout(() => {
          this.router.navigate(['/verify-email'], { queryParams: { email: this.email.trim().toLowerCase() } });
        }, 300);
      },

      error: (error) => {
        this.isLoading = false;

        this.errorMessage =
          error.error?.message ||
          error.error?.error ||
          'Une erreur est survenue lors de la création du compte.';
      }
    });
  }
}