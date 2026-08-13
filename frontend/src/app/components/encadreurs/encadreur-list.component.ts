import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { EncadreurService } from '../../services/encadreur.service';
import { Encadreur } from '../../models/encadreur.model';
import { ConfirmService } from '../../shared/confirm.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-encadreur-list',
  templateUrl: './encadreur-list.component.html'
})
export class EncadreurListComponent implements OnInit {
  encadreurs: Encadreur[] = [];
  loading = true;

  constructor(
    private encadreurService: EncadreurService,
    private router: Router,
    private confirmService: ConfirmService,
    private toast: ToastService
  ) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.encadreurService.getAll().subscribe({
      next: (data) => { this.encadreurs = data; this.loading = false; },
      error: () => {
        this.toast.error('Erreur lors du chargement des encadreurs.');
        this.loading = false;
      }
    });
  }

  modifier(id: number | undefined): void {
    if (id) this.router.navigate(['/encadreurs', id, 'modifier']);
  }

  async supprimer(encadreur: Encadreur): Promise<void> {
    if (!encadreur.id) return;
    const ok = await this.confirmService.ask({
      title: 'Supprimer l\'encadreur',
      message: `Confirmer la suppression de ${encadreur.nom} ?`,
      confirmLabel: 'Supprimer',
      danger: true
    });
    if (!ok) return;

    this.encadreurService.delete(encadreur.id).subscribe({
      next: () => {
        this.toast.success('Encadreur supprimé avec succès.');
        this.charger();
      },
      error: (err) => this.toast.error(err?.error?.detail || err?.error?.message || 'Erreur lors de la suppression.')
    });
  }
}
