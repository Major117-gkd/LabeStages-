import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Etudiant } from '../models/etudiant.model';
import { API_BASE_URL } from './api-config';

@Injectable({ providedIn: 'root' })
export class EtudiantService {
  private baseUrl = `${API_BASE_URL}/etudiants`;

  constructor(private http: HttpClient) {}

  getAll(q?: string): Observable<Etudiant[]> {
    const url = q ? `${this.baseUrl}?q=${encodeURIComponent(q)}` : this.baseUrl;
    return this.http.get<Etudiant[]>(url);
  }

  getById(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(`${this.baseUrl}/${id}`);
  }

  create(etudiant: Etudiant): Observable<Etudiant> {
    return this.http.post<Etudiant>(this.baseUrl, etudiant);
  }

  update(id: number, etudiant: Etudiant): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${this.baseUrl}/${id}`, etudiant);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
