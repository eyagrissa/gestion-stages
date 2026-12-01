import { Component, inject } from '@angular/core';
import {
  Routes,
  Router,
  CanActivateFn
} from '@angular/router';

import { Login } from './features/auth/pages/login/login';
import { Register } from './features/auth/pages/register/register';
import { Landing } from './features/landing/landing';

import { AuthService, UserRole } from './core/auth/auth.service';

import { StudentProfileComponent } from './features/student/pages/profile/student-profile';
import { Offers } from './features/company/pages/offers/offers';

const roleGuard = (allowedRoles: UserRole[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    if (!authService.isAuthenticated()) {
      return router.createUrlTree(['/login']);
    }

    const user = authService.getCurrentUser();

    if (!user || !allowedRoles.includes(user.role)) {
      return router.createUrlTree(['/login']);
    }

    return true;
  };
};

@Component({
  selector: 'app-admin-placeholder',
  standalone: true,
  template: `
    <main class="placeholder-page">
      <h1>Espace administrateur STAGIA</h1>
      <p>Le tableau de bord est connecté aux endpoints administrateur.</p>
    </main>
  `
})
class AdminPlaceholder {}

export const routes: Routes = [
  {
    path: '',
    component: Landing
  },

  {
    path: 'login',
    component: Login
  },

  {
    path: 'register',
    component: Register
  },

  {
    path: 'student/profile',
    component: StudentProfileComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },

  {
    path: 'company',
    canActivate: [roleGuard(['COMPANY'])],
    children: [
      {
        path: '',
        redirectTo: 'offers',
        pathMatch: 'full'
      },
      {
        path: 'offers',
        component: Offers
      }
    ]
  },

  {
    path: 'admin',
    component: AdminPlaceholder,
    canActivate: [roleGuard(['ADMIN'])]
  },

  {
    path: '**',
    redirectTo: ''
  }
];
