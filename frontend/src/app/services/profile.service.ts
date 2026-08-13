import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ProfileResponse {
  email: string;
  role: string;
  nom?: string;
  prenom?: string;
  matricule?: string;
  specialite?: string;
}

export interface UpdateInfoRequest {
  nom?: string;
  prenom?: string;
  specialite?: string;
}

export interface UpdatePasswordRequest {
  oldPassword?: string;
  newPassword?: string;
}

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private apiUrl = `${environment.apiUrl}/v1/profile`;

  constructor(private http: HttpClient) {}

  getProfile(): Observable<ProfileResponse> {
    return this.http.get<ProfileResponse>(this.apiUrl);
  }

  updateInfo(req: UpdateInfoRequest): Observable<ProfileResponse> {
    return this.http.put<ProfileResponse>(`${this.apiUrl}/info`, req);
  }

  updatePassword(req: UpdatePasswordRequest): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/password`, req);
  }
}
