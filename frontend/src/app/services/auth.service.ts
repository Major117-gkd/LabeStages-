import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/v1/auth`;
  private readonly TOKEN_KEY = 'labe_stages_jwt';
  private readonly ROLE_KEY  = 'labe_stages_role';
  private readonly EMAIL_KEY = 'labe_stages_email';

  public isAuthenticated = signal<boolean>(this.hasToken());
  public currentRole = signal<string>(this.getRole());

  constructor(private http: HttpClient, private router: Router) {}

  login(credentials: { email: string; password: string }): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/authenticate`, credentials).pipe(
      tap(response => {
        if (response.token) {
          localStorage.setItem(this.TOKEN_KEY, response.token);
          localStorage.setItem(this.ROLE_KEY,  response.role  ?? '');
          localStorage.setItem(this.EMAIL_KEY, response.email ?? '');
          this.isAuthenticated.set(true);
          this.currentRole.set(response.role ?? '');
        }
      })
    );
  }

  logout() {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.EMAIL_KEY);
    this.isAuthenticated.set(false);
    this.currentRole.set('');
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  getRole(): string {
    return localStorage.getItem(this.ROLE_KEY) ?? '';
  }

  getEmail(): string {
    return localStorage.getItem(this.EMAIL_KEY) ?? '';
  }

  hasToken(): boolean {
    return !!this.getToken();
  }

  isAdmin(): boolean {
    return this.getRole() === 'ADMIN';
  }

  isEncadreur(): boolean {
    return this.getRole() === 'ENCADREUR';
  }

  isEtudiant(): boolean {
    return this.getRole() === 'ETUDIANT';
  }
}
