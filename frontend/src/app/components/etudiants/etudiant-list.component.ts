import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { EtudiantService } from '../../services/etudiant.service';
import { Etudiant } from '../../models/etudiant.model';
import { ConfirmService } from '../../shared/confirm.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-etudiant-list',
  templateUrl: './etudiant-list.component.html'
})
export class EtudiantListComponent implements OnInit {
  etudiants: Etudiant[] = [];
  loading = true;
  recherche = '';

  constructor(
    private etudiantService: EtudiantService,
    private router: Router,
    private confirmService: ConfirmService,
    private toast: ToastService
  ) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.etudiantService.getAll(this.recherche).subscribe({
      next: (data) => { this.etudiants = data; this.loading = false; },
      error: () => {
        this.toast.error('Erreur lors du chargement des étudiants.');
        this.loading = false;
      }
    });
  }

  onRecherche(): void {
    this.charger();
  }

  modifier(id: number | undefined): void {
    if (id) this.router.navigate(['/etudiants', id, 'modifier']);
  }

  async supprimer(etudiant: Etudiant): Promise<void> {
    if (!etudiant.id) return;
    const ok = await this.confirmService.ask({
      title: 'Supprimer l\'étudiant',
      message: `Confirmer la suppression de ${etudiant.prenom} ${etudiant.nom} (${etudiant.matricule}) ?`,
      confirmLabel: 'Supprimer',
      danger: true
    });
    if (!ok) return;

    this.etudiantService.delete(etudiant.id).subscribe({
      next: () => {
        this.toast.success('Étudiant supprimé avec succès.');
        this.charger();
      },
      error: (err) => this.toast.error(err?.error?.detail || err?.error?.message || 'Erreur lors de la suppression.')
    });
  }
}
