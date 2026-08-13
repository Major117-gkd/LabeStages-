import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Tache, StatutTache } from '../models/tache.model';

@Injectable({
  providedIn: 'root'
})
export class TacheService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getTachesByTheme(themeId: number): Observable<Tache[]> {
    return this.http.get<Tache[]>(`${this.apiUrl}/themes/${themeId}/taches`);
  }

  createTache(themeId: number, tache: Tache): Observable<Tache> {
    return this.http.post<Tache>(`${this.apiUrl}/themes/${themeId}/taches`, tache);
  }

  updateTache(id: number, tache: Tache): Observable<Tache> {
    return this.http.put<Tache>(`${this.apiUrl}/taches/${id}`, tache);
  }

  updateStatut(id: number, statut: StatutTache): Observable<Tache> {
    return this.http.patch<Tache>(`${this.apiUrl}/taches/${id}/statut`, { statut });
  }

  deleteTache(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/taches/${id}`);
  }
}
