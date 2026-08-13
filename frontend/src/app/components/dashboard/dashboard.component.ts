import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../../services/dashboard.service';
import { AuthService } from '../../services/auth.service';
import { ThemeService } from '../../services/theme.service';
import { Dashboard } from '../../models/dashboard.model';
import { EtudiantDashboard } from '../../models/etudiant-dashboard.model';
import { EncadreurDashboard } from '../../models/encadreur-dashboard.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  stats: Dashboard | null = null;
  etudiantStats: EtudiantDashboard | null = null;
  encadreurStats: EncadreurDashboard | null = null;

  loading = true;
  error = '';

  isEtudiant: boolean;
  isEncadreur: boolean;

  uploading = false;
  uploadSuccess = false;
  uploadError = '';

  constructor(
    private dashboardService: DashboardService,
    private themeService: ThemeService,
    public authService: AuthService
  ) {
    this.isEtudiant  = this.authService.isEtudiant();
    this.isEncadreur = this.authService.isEncadreur();
  }

  ngOnInit(): void {
    if (this.isEtudiant) {
      this.dashboardService.getEtudiantStats().subscribe({
        next: (data) => { this.etudiantStats = data; this.loading = false; },
        error: () => { this.error = "Impossible de charger votre tableau de bord."; this.loading = false; }
      });
    } else if (this.isEncadreur) {
      this.dashboardService.getEncadreurStats().subscribe({
        next: (data) => { this.encadreurStats = data; this.loading = false; },
        error: () => { this.error = "Impossible de charger votre tableau de bord."; this.loading = false; }
      });
    } else {
      this.dashboardService.getStats().subscribe({
        next: (data) => { this.stats = data; this.loading = false; },
        error: () => { this.error = "Impossible de charger le tableau de bord. Vérifiez que l'API est démarrée."; this.loading = false; }
      });
    }
  }

  // Etudiant helpers
  get progressPct(): number {
    if (!this.etudiantStats || this.etudiantStats.tachesTotal === 0) return 0;
    return Math.round((this.etudiantStats.tachesTerminees / this.etudiantStats.tachesTotal) * 100);
  }

  // Encadreur helpers
  get capaciteUsedPct(): number {
    if (!this.encadreurStats || this.encadreurStats.disponibilite === 0) return 0;
    return Math.min(100, Math.round((this.encadreurStats.nombreProjetsSuivis / this.encadreurStats.disponibilite) * 100));
  }

  statutClass(statut: string | null): string {
    switch (statut) {
      case 'EN_ATTENTE': return 'bg-amber-100 text-amber-800 border-amber-200';
      case 'VALIDE':     return 'bg-emerald-100 text-emerald-800 border-emerald-200';
      case 'REJETE':     return 'bg-red-100 text-red-800 border-red-200';
      case 'SOUTENU':    return 'bg-blue-100 text-blue-800 border-blue-200';
      default:           return 'bg-slate-100 text-slate-600 border-slate-200';
    }
  }

  statutLabel(statut: string | null): string {
    switch (statut) {
      case 'EN_ATTENTE': return '⏳ En attente';
      case 'VALIDE':     return '✅ Validé';
      case 'REJETE':     return '❌ Rejeté';
      case 'SOUTENU':    return '🎓 Soutenu';
      default:           return '—';
    }
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file && this.etudiantStats && this.etudiantStats.themeId) {
      this.uploadRapport(file, this.etudiantStats.themeId);
    }
  }

  uploadRapport(file: File, themeId: number): void {
    this.uploading = true;
    this.uploadSuccess = false;
    this.uploadError = '';

    this.themeService.uploadRapport(themeId, file).subscribe({
      next: () => {
        this.uploading = false;
        this.uploadSuccess = true;
        if (this.etudiantStats) {
          this.etudiantStats.rapportSoumis = true;
        }
        setTimeout(() => this.uploadSuccess = false, 3000);
      },
      error: (err) => {
        this.uploading = false;
        this.uploadError = err.error?.message || "Erreur lors du téléversement du rapport.";
        setTimeout(() => this.uploadError = '', 5000);
      }
    });
  }

  downloadRapport(): void {
    if (this.etudiantStats && this.etudiantStats.themeId && this.etudiantStats.rapportSoumis) {
      this.themeService.downloadRapport(this.etudiantStats.themeId).subscribe((blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `Rapport_${this.etudiantStats!.etudiantNom}_${this.etudiantStats!.etudiantPrenom}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
      });
    }
  }

  downloadRapportEncadreur(themeId: number, etudiantNom: string, etudiantPrenom: string): void {
    this.themeService.downloadRapport(themeId).subscribe((blob) => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `Rapport_${etudiantNom}_${etudiantPrenom}.pdf`;
      a.click();
      window.URL.revokeObjectURL(url);
    });
  }
}
