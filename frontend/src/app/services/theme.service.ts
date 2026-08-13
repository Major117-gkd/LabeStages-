import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Theme, StatutTheme } from '../models/theme.model';
import { API_BASE_URL } from './api-config';

export interface ThemeFilters {
  statut?: StatutTheme | '';
  domaine?: string;
  q?: string;
}

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private baseUrl = `${API_BASE_URL}/themes`;

  constructor(private http: HttpClient) {}

  getAll(filters?: ThemeFilters): Observable<Theme[]> {
    let params = new HttpParams();
    if (filters?.statut) params = params.set('statut', filters.statut);
    if (filters?.domaine?.trim()) params = params.set('domaine', filters.domaine.trim());
    if (filters?.q?.trim()) params = params.set('q', filters.q.trim());
    return this.http.get<Theme[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Theme> {
    return this.http.get<Theme>(`${this.baseUrl}/${id}`);
  }

  create(theme: Theme): Observable<Theme> {
    return this.http.post<Theme>(this.baseUrl, theme);
  }

  update(id: number, theme: Theme): Observable<Theme> {
    return this.http.put<Theme>(`${this.baseUrl}/${id}`, theme);
  }

  changerStatut(id: number, statut: StatutTheme): Observable<Theme> {
    return this.http.patch<Theme>(`${this.baseUrl}/${id}/statut`, { statut });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  uploadRapport(id: number, file: File): Observable<Theme> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<Theme>(`${this.baseUrl}/${id}/rapport`, formData);
  }

  downloadRapport(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${id}/rapport/download`, { responseType: 'blob' });
  }
}
