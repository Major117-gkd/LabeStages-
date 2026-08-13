import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html'
})
export class AppComponent {
  title = 'LabéStages';
  sidebarOpen = false;

  constructor(public router: Router, public authService: AuthService) {}

  get isLoginPage(): boolean {
    return this.router.url === '/login';
  }

  get isAdmin(): boolean     { return this.authService.isAdmin(); }
  get isEncadreur(): boolean { return this.authService.isEncadreur(); }
  get isEtudiant(): boolean  { return this.authService.isEtudiant(); }
  get currentEmail(): string { return this.authService.getEmail(); }
  get currentRole(): string  { return this.authService.getRole(); }

  toggleSidebar(): void  { this.sidebarOpen = !this.sidebarOpen; }
  closeSidebar(): void   { this.sidebarOpen = false; }
  logout(): void         { this.authService.logout(); }
}
