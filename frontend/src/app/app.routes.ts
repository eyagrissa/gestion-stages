import { Component, inject } from '@angular/core';
import {
  Routes,
  Router,
  CanActivateFn
} from '@angular/router';

import { Login } from './features/auth/pages/login/login';
import { Register } from './features/auth/pages/register/register';
import { Landing } from './features/landing/landing';
import { VerifyEmail } from './features/auth/pages/verify-email/verify-email';
import { ForgotPassword } from './features/auth/pages/forgot-password/forgot-password';

import { AuthService, UserRole } from './core/auth/auth.service';

import { StudentProfileComponent } from './features/student/pages/profile/student-profile';
import { Offers } from './features/company/pages/offers/offers';
import { StudentDashboardComponent } from './features/student/pages/dashboard/dashboard';
import { StudentCatalogComponent } from './features/student/pages/catalog/catalog';
import { OfferDetailComponent } from './features/student/pages/offer-detail/offer-detail';
import { StudentApplicationsComponent } from './features/student/pages/applications/applications';
import { Dashboard as CompanyDashboard } from './features/company/pages/dashboard/dashboard';
import { Profile as CompanyProfile } from './features/company/pages/profile/profile';
import { Applications as CompanyApplications } from './features/company/pages/applications/applications';
import { AdministrationComponent } from './features/administration/administration';
import { AcademicPortalComponent } from './features/academic/academic-portal';
import { MessagesComponent } from './features/messages/messages';
import { StudentInternship } from './features/student/pages/internship/internship';
import { CompanyInternships } from './features/company/pages/internships/internships';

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
    path: 'verify-email',
    component: VerifyEmail
  },
  {
    path: 'forgot-password',
    component: ForgotPassword
  },

  {
    path: 'student/profile',
    component: StudentProfileComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },
  {
    path: 'student/dashboard',
    component: StudentDashboardComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },
  {
    path: 'student/catalog',
    component: StudentCatalogComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },
  {
    path: 'student/offers/:id',
    component: OfferDetailComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },
  {
    path: 'student/applications',
    component: StudentApplicationsComponent,
    canActivate: [roleGuard(['STUDENT'])]
  },
  {
    path: 'student/internship',
    component: StudentInternship,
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
      },
      {
        path: 'dashboard',
        component: CompanyDashboard
      },
      {
        path: 'profile',
        component: CompanyProfile
      },
      {
        path: 'applications',
        component: CompanyApplications
      },
      {
        path: 'internships',
        component: CompanyInternships
      }
    ]
  },

  {
    path: 'admin',
    component: AdministrationComponent,
    canActivate: [roleGuard(['ADMIN'])]
  },
  {
    path: 'administration',
    redirectTo: 'admin',
    pathMatch: 'full'
  },
  {
    path: 'academic',
    component: AcademicPortalComponent,
    canActivate: [roleGuard(['DEPARTMENT_HEAD', 'SECRETARY', 'DIRECTOR', 'SUPERVISOR', 'ADMIN'])]
  },
  {
    path: 'messages',
    component: MessagesComponent,
    canActivate: [roleGuard(['STUDENT', 'COMPANY', 'ADMIN', 'DEPARTMENT_HEAD', 'SECRETARY', 'DIRECTOR', 'SUPERVISOR'])]
  },

  {
    path: '**',
    redirectTo: ''
  }
];
