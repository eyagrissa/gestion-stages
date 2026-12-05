import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './core/auth/auth.service';
import { AppShellComponent } from './shared/components/app-shell/app-shell';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, AppShellComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  private router = inject(Router);
  private auth = inject(AuthService);

  isPublicRoute = true;

  constructor() {
    this.updateRouteState(this.router.url);
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(e => this.updateRouteState(e.urlAfterRedirects));
  }

  private updateRouteState(url: string): void {
    const path = url.split('?')[0];
    this.isPublicRoute = ['/', '/login', '/register', '/verify-email', '/forgot-password'].includes(path);
  }

  get showShell(): boolean {
    return !this.isPublicRoute && this.auth.isAuthenticated();
  }
}
