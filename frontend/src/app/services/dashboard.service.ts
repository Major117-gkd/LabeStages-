import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Dashboard } from '../models/dashboard.model';
import { EtudiantDashboard } from '../models/etudiant-dashboard.model';
import { EncadreurDashboard } from '../models/encadreur-dashboard.model';
import { API_BASE_URL } from './api-config';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private baseUrl = `${API_BASE_URL}/dashboard`;

  constructor(private http: HttpClient) {}

  getStats(): Observable<Dashboard> {
    return this.http.get<Dashboard>(this.baseUrl);
  }

  getEtudiantStats(): Observable<EtudiantDashboard> {
    return this.http.get<EtudiantDashboard>(`${this.baseUrl}/etudiant`);
  }

  getEncadreurStats(): Observable<EncadreurDashboard> {
    return this.http.get<EncadreurDashboard>(`${this.baseUrl}/encadreur`);
  }
}
