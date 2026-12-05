import { Component, OnInit, inject, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService, UserRole } from '../../../core/auth/auth.service';
import { NotificationItem, NotificationService } from '../../../core/notification/notification.service';

interface NavLink {
  label: string;
  route: string;
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './app-shell.html',
  styleUrl: './app-shell.scss'
})
export class AppShellComponent implements OnInit {
  private auth = inject(AuthService);
  private notificationsApi = inject(NotificationService);
  private router = inject(Router);

  notifications: NotificationItem[] = [];
  unreadCount = 0;
  showNotifications = false;
  mobileMenuOpen = false;

  get user() {
    return this.auth.getCurrentUser();
  }

  get homeRoute(): string {
    const role = this.user?.role;
    if (role === 'STUDENT') return '/student/dashboard';
    if (role === 'COMPANY') return '/company/dashboard';
    if (role === 'ADMIN') return '/admin';
    if (role === 'DEPARTMENT_HEAD' || role === 'SECRETARY' || role === 'DIRECTOR' || role === 'SUPERVISOR') {
      return '/academic';
    }
    return '/';
  }

  get navLinks(): NavLink[] {
    const role: UserRole | undefined = this.user?.role;
    if (role === 'STUDENT') {
      return [
        { label: 'Tableau de bord', route: '/student/dashboard' },
        { label: 'Catalogue', route: '/student/catalog' },
        { label: 'Candidatures', route: '/student/applications' },
        { label: 'Mon stage', route: '/student/internship' },
        { label: 'Messagerie', route: '/messages' },
        { label: 'Profil', route: '/student/profile' }
      ];
    }
    if (role === 'COMPANY') {
      return [
        { label: 'Tableau de bord', route: '/company/dashboard' },
        { label: 'Mes offres', route: '/company/offers' },
        { label: 'Candidatures', route: '/company/applications' },
        { label: 'Stagiaires', route: '/company/internships' },
        { label: 'Messagerie', route: '/messages' },
        { label: 'Profil', route: '/company/profile' }
      ];
    }
    if (role === 'ADMIN') {
      return [
        { label: 'Administration', route: '/admin' },
        { label: 'Pilotage académique', route: '/academic' },
        { label: 'Messagerie', route: '/messages' }
      ];
    }
    if (role === 'DEPARTMENT_HEAD' || role === 'SECRETARY' || role === 'DIRECTOR' || role === 'SUPERVISOR') {
      return [
        { label: 'Mon espace', route: '/academic' },
        { label: 'Messagerie', route: '/messages' }
      ];
    }
    return [];
  }

  ngOnInit(): void {
    this.refreshNotifications();
  }

  refreshNotifications(): void {
    if (!this.auth.isAuthenticated()) return;
    this.notificationsApi.getUnreadCount().subscribe({
      next: res => (this.unreadCount = res.count),
      error: () => {}
    });
    this.notificationsApi.getAll().subscribe({
      next: list => (this.notifications = list.slice(0, 12)),
      error: () => {}
    });
  }

  toggleNotifications(event: Event): void {
    event.stopPropagation();
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      this.refreshNotifications();
    }
  }

  @HostListener('document:click')
  closeDropdowns(): void {
    this.showNotifications = false;
  }

  openNotification(item: NotificationItem): void {
    if (!item.read) {
      this.notificationsApi.markRead(item.id).subscribe({
        next: () => {
          item.read = true;
          this.unreadCount = Math.max(0, this.unreadCount - 1);
        }
      });
    }
    this.showNotifications = false;
    if (item.resourceUrl) {
      this.router.navigateByUrl(item.resourceUrl);
    }
  }

  markAllRead(): void {
    this.notificationsApi.markAllRead().subscribe({
      next: () => {
        this.notifications = this.notifications.map(n => ({ ...n, read: true }));
        this.unreadCount = 0;
      }
    });
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
