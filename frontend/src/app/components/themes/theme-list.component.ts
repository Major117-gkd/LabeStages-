import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ThemeService } from '../../services/theme.service';
import { Theme, StatutTheme } from '../../models/theme.model';
import { ConfirmService } from '../../shared/confirm.service';
import { ToastService } from '../../shared/toast.service';
import { STATUTS, libelleStatut } from '../../shared/statut.util';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-theme-list',
  templateUrl: './theme-list.component.html',
  styleUrls: ['./theme-list.component.css']
})
export class ThemeListComponent implements OnInit {
  themes: Theme[] = [];
  loading = true;
  statuts = STATUTS;
  libelleStatut = libelleStatut;

  filtreStatut: StatutTheme | '' = '';
  filtreDomaine = '';
  filtreRecherche = '';

  constructor(
    private themeService: ThemeService,
    private router: Router,
    private confirmService: ConfirmService,
    private toast: ToastService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.themeService.getAll({
      statut: this.filtreStatut || undefined,
      domaine: this.filtreDomaine,
      q: this.filtreRecherche
    }).subscribe({
      next: (data) => { this.themes = data; this.loading = false; },
      error: () => {
        this.toast.error('Erreur lors du chargement des thèmes.');
        this.loading = false;
      }
    });
  }

  appliquerFiltres(): void {
    this.charger();
  }

  reinitialiserFiltres(): void {
    this.filtreStatut = '';
    this.filtreDomaine = '';
    this.filtreRecherche = '';
    this.charger();
  }

  nomEtudiant(t: Theme): string {
    const e: any = t.etudiant;
    return e?.nom ? `${e.prenom} ${e.nom}` : `#${e?.id}`;
  }

  nomEncadreur(t: Theme): string {
    const en: any = t.encadreur;
    return en?.nom ? en.nom : `#${en?.id}`;
  }

  modifier(id: number | undefined): void {
    if (id) this.router.navigate(['/themes', id, 'modifier']);
  }

  changerStatut(theme: Theme, statut: StatutTheme): void {
    if (!theme.id || theme.statut === statut) return;
    this.themeService.changerStatut(theme.id, statut).subscribe({
      next: () => {
        this.toast.success('Statut mis à jour.');
        this.charger();
      },
      error: (err) => this.toast.error(err?.error?.detail || err?.error?.message || 'Erreur lors du changement de statut.')
    });
  }

  async supprimer(theme: Theme): Promise<void> {
    if (!theme.id) return;
    const ok = await this.confirmService.ask({
      title: 'Supprimer le thème',
      message: `Confirmer la suppression de « ${theme.titre} » ?`,
      confirmLabel: 'Supprimer',
      danger: true
    });
    if (!ok) return;

    this.themeService.delete(theme.id).subscribe({
      next: () => {
        this.toast.success('Thème supprimé avec succès.');
        this.charger();
      },
      error: (err) => this.toast.error(err?.error?.detail || err?.error?.message || 'Erreur lors de la suppression.')
    });
  }

  onFileSelected(event: any, theme: Theme): void {
    if (!theme.id) return;
    const file: File = event.target.files[0];
    if (file) {
      if (file.type !== 'application/pdf') {
        this.toast.error('Seuls les fichiers PDF sont autorisés.');
        return;
      }
      this.toast.success('Téléversement en cours...');
      this.themeService.uploadRapport(theme.id, file).subscribe({
        next: (updatedTheme) => {
          this.toast.success('Rapport téléversé avec succès.');
          this.charger();
        },
        error: (err) => this.toast.error(err?.error?.detail || 'Erreur lors du téléversement du fichier.')
      });
    }
  }

  downloadRapport(theme: Theme): void {
    if (theme.id && theme.rapportPath) {
      this.themeService.downloadRapport(theme.id).subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = theme.rapportPath!;
          document.body.appendChild(a);
          a.click();
          window.URL.revokeObjectURL(url);
          document.body.removeChild(a);
        },
        error: () => this.toast.error('Erreur lors du téléchargement du rapport.')
      });
    }
  }
}
