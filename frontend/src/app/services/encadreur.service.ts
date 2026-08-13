import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Encadreur } from '../models/encadreur.model';
import { API_BASE_URL } from './api-config';

@Injectable({ providedIn: 'root' })
export class EncadreurService {
  private baseUrl = `${API_BASE_URL}/encadreurs`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Encadreur[]> {
    return this.http.get<Encadreur[]>(this.baseUrl);
  }

  getById(id: number): Observable<Encadreur> {
    return this.http.get<Encadreur>(`${this.baseUrl}/${id}`);
  }

  create(encadreur: Encadreur): Observable<Encadreur> {
    return this.http.post<Encadreur>(this.baseUrl, encadreur);
  }

  update(id: number, encadreur: Encadreur): Observable<Encadreur> {
    return this.http.put<Encadreur>(`${this.baseUrl}/${id}`, encadreur);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
