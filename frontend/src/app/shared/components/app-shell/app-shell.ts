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

  private navCacheRole: UserRole | undefined;
  private navCache: NavLink[] = [];

  private readonly icons: Record<string, string> = {
    dashboard: 'M3 12l9-8 9 8M5 10v10h5v-6h4v6h5V10',
    catalog: 'M21 21l-4.3-4.3M11 18a7 7 0 100-14 7 7 0 000 14z',
    applications: 'M9 12h6M9 16h6M7 3h7l5 5v13H7zM14 3v5h5',
    internship: 'M4 8h16v11H4zM9 8V5h6v3',
    messages: 'M4 5h16v11H9l-5 4z',
    profile: 'M12 12a4 4 0 100-8 4 4 0 000 8zM4 21c0-4 4-6 8-6s8 2 8 6',
    offers: 'M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z',
    admin: 'M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z',
    academic: 'M2 9l10-5 10 5-10 5zM6 11v5c3 2 9 2 12 0v-5'
  };
  iconFor(route: string): string {
    if (route.includes('catalog')) return this.icons['catalog'];
    if (route.includes('applications')) return this.icons['applications'];
    if (route.includes('internship')) return this.icons['internship'];
    if (route.includes('messages')) return this.icons['messages'];
    if (route.includes('profile')) return this.icons['profile'];
    if (route.includes('offers')) return this.icons['offers'];
    if (route.includes('admin')) return this.icons['admin'];
    if (route.includes('academic')) return this.icons['academic'];
    return this.icons['dashboard'];
  }

  trackByRoute = (_: number, link: NavLink) => link.route;
  trackById = (_: number, n: NotificationItem) => n.id;

  get navLinks(): NavLink[] {
    const role: UserRole | undefined = this.user?.role;
    if (role !== this.navCacheRole || !this.navCache.length) {
      this.navCacheRole = role;
      this.navCache = this.buildNavLinks(role);
    }
    return this.navCache;
  }

  private buildNavLinks(role: UserRole | undefined): NavLink[] {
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
