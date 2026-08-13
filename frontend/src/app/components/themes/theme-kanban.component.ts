import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { TacheService } from '../../services/tache.service';
import { ThemeService } from '../../services/theme.service';
import { Tache, StatutTache } from '../../models/tache.model';
import { Theme } from '../../models/theme.model';
import { ToastService } from '../../shared/toast.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';

@Component({
  selector: 'app-theme-kanban',
  templateUrl: './theme-kanban.component.html',
  styleUrls: ['./theme-kanban.component.css']
})
export class ThemeKanbanComponent implements OnInit {
  themeId!: number;
  theme: Theme | null = null;
  taches: Tache[] = [];
  loading = true;

  tachesAFaire: Tache[] = [];
  tachesEnCours: Tache[] = [];
  tachesTerminees: Tache[] = [];

  showForm = false;
  tacheForm: FormGroup;
  editingTacheId: number | null = null;
  quickAddTitre = '';

  constructor(
    private route: ActivatedRoute,
    private tacheService: TacheService,
    private themeService: ThemeService,
    private toast: ToastService,
    private fb: FormBuilder
  ) {
    this.tacheForm = this.fb.group({
      titre: ['', Validators.required],
      description: ['']
    });
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.themeId = +idParam;
      this.chargerTheme();
      this.chargerTaches();
    }
  }

  chargerTheme(): void {
    this.themeService.getById(this.themeId).subscribe({
      next: (data) => this.theme = data,
      error: () => this.toast.error('Impossible de charger le thème.')
    });
  }

  chargerTaches(): void {
    this.loading = true;
    this.tacheService.getTachesByTheme(this.themeId).subscribe({
      next: (data) => {
        this.taches = data;
        this.repartirTaches();
        this.loading = false;
      },
      error: () => {
        this.toast.error('Erreur lors du chargement des tâches.');
        this.loading = false;
      }
    });
  }

  repartirTaches(): void {
    this.tachesAFaire = this.taches.filter(t => t.statut === StatutTache.A_FAIRE);
    this.tachesEnCours = this.taches.filter(t => t.statut === StatutTache.EN_COURS);
    this.tachesTerminees = this.taches.filter(t => t.statut === StatutTache.TERMINE);
  }

  changerStatut(tache: Tache, nouveauStatutStr: string): void {
    const nouveauStatut = nouveauStatutStr as StatutTache;
    if (!tache.id || tache.statut === nouveauStatut) return;
    this.tacheService.updateStatut(tache.id, nouveauStatut).subscribe({
      next: () => {
        this.toast.success('Statut mis à jour.');
        this.chargerTaches();
      },
      error: () => this.toast.error('Erreur lors de la mise à jour.')
    });
  }

  supprimerTache(tache: Tache): void {
    if (!tache.id) return;
    if (confirm(`Supprimer la tâche "${tache.titre}" ?`)) {
      this.tacheService.deleteTache(tache.id).subscribe({
        next: () => {
          this.toast.success('Tâche supprimée.');
          this.chargerTaches();
        },
        error: () => this.toast.error('Erreur lors de la suppression.')
      });
    }
  }

  ouvrirFormulaireNouveau(): void {
    this.showForm = true;
    this.editingTacheId = null;
    this.tacheForm.reset();
  }

  ouvrirFormulaireEdition(tache: Tache): void {
    this.showForm = true;
    this.editingTacheId = tache.id || null;
    this.tacheForm.patchValue({
      titre: tache.titre,
      description: tache.description
    });
  }

  fermerFormulaire(): void {
    this.showForm = false;
    this.editingTacheId = null;
  }

  soumettreTache(): void {
    if (this.tacheForm.invalid) return;

    const tacheData: Tache = {
      titre: this.tacheForm.value.titre,
      description: this.tacheForm.value.description,
      statut: StatutTache.A_FAIRE // Par défaut
    };

    if (this.editingTacheId) {
      // Édition: On garde le statut actuel (bien qu'il ne soit pas dans le form)
      const existing = this.taches.find(t => t.id === this.editingTacheId);
      if (existing) tacheData.statut = existing.statut;

      this.tacheService.updateTache(this.editingTacheId, tacheData).subscribe({
        next: () => {
          this.toast.success('Tâche modifiée.');
          this.fermerFormulaire();
          this.chargerTaches();
        },
        error: () => this.toast.error('Erreur lors de la modification.')
      });
    } else {
      // Création
      this.tacheService.createTache(this.themeId, tacheData).subscribe({
        next: () => {
          this.toast.success('Tâche ajoutée.');
          this.fermerFormulaire();
          this.chargerTaches();
        },
        error: () => this.toast.error('Erreur lors de la création.')
      });
    }
  }

  onTacheDrop(event: CdkDragDrop<Tache[]>): void {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      transferArrayItem(
        event.previousContainer.data,
        event.container.data,
        event.previousIndex,
        event.currentIndex
      );

      const tache = event.container.data[event.currentIndex];
      let nouveauStatut = StatutTache.A_FAIRE;
      
      if (event.container.id === 'enCoursList') {
        nouveauStatut = StatutTache.EN_COURS;
      } else if (event.container.id === 'termineList') {
        nouveauStatut = StatutTache.TERMINE;
      } else if (event.container.id === 'aFaireList') {
        nouveauStatut = StatutTache.A_FAIRE;
      }

      if (tache.statut !== nouveauStatut && tache.id) {
        tache.statut = nouveauStatut;
        // Appel silencieux à l'API, si erreur on recharge
        this.tacheService.updateStatut(tache.id, nouveauStatut).subscribe({
          error: () => {
            this.toast.error('Erreur de synchronisation, rechargement...');
            this.chargerTaches();
          }
        });
      }
    }
  }

  ajouterTacheRapide(): void {
    if (!this.quickAddTitre.trim()) return;

    const tacheData: Tache = {
      titre: this.quickAddTitre.trim(),
      statut: StatutTache.A_FAIRE
    };

    // On l'ajoute directement visuellement pour la réactivité
    this.tachesAFaire.push(tacheData);
    const index = this.tachesAFaire.length - 1;
    this.quickAddTitre = '';

    this.tacheService.createTache(this.themeId, tacheData).subscribe({
      next: (data) => {
        // Met à jour avec le vrai ID
        this.tachesAFaire[index] = data;
        this.taches.push(data);
      },
      error: () => {
        this.toast.error('Erreur lors de la création rapide.');
        this.tachesAFaire.pop(); // on retire si erreur
      }
    });
  }
}
