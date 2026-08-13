import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ThemeService } from '../../services/theme.service';
import { EtudiantService } from '../../services/etudiant.service';
import { EncadreurService } from '../../services/encadreur.service';
import { Etudiant } from '../../models/etudiant.model';
import { Encadreur } from '../../models/encadreur.model';
import { STATUTS, libelleStatut } from '../../shared/statut.util';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-theme-form',
  templateUrl: './theme-form.component.html'
})
export class ThemeFormComponent implements OnInit {
  form: FormGroup;
  isEdition = false;
  themeId: number | null = null;
  errorMsg = '';
  submitting = false;

  etudiants: Etudiant[] = [];
  encadreurs: Encadreur[] = [];
  statuts = STATUTS;
  libelleStatut = libelleStatut;

  constructor(
    private fb: FormBuilder,
    private themeService: ThemeService,
    private etudiantService: EtudiantService,
    private encadreurService: EncadreurService,
    private route: ActivatedRoute,
    private router: Router,
    private toast: ToastService
  ) {
    this.form = this.fb.group({
      titre: ['', Validators.required],
      description: ['', Validators.required],
      domaine: ['', Validators.required],
      statut: ['EN_ATTENTE', Validators.required],
      etudiantId: [null, Validators.required],
      encadreurId: [null, Validators.required]
    });
  }

  ngOnInit(): void {
    this.etudiantService.getAll().subscribe(data => this.etudiants = data);
    this.encadreurService.getAll().subscribe(data => this.encadreurs = data);

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdition = true;
      this.themeId = +idParam;
      this.themeService.getById(this.themeId).subscribe({
        next: (t) => this.form.patchValue({
          titre: t.titre,
          description: t.description,
          domaine: t.domaine,
          statut: t.statut,
          etudiantId: (t.etudiant as any)?.id,
          encadreurId: (t.encadreur as any)?.id
        }),
        error: () => this.errorMsg = "Impossible de charger le thème."
      });
    }
  }

  get f() { return this.form.controls; }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting = true;
    this.errorMsg = '';

    const v = this.form.value;
    const payload = {
      titre: v.titre,
      description: v.description,
      domaine: v.domaine,
      statut: v.statut,
      etudiant: { id: v.etudiantId },
      encadreur: { id: v.encadreurId }
    };

    const obs = this.isEdition && this.themeId
      ? this.themeService.update(this.themeId, payload as any)
      : this.themeService.create(payload as any);

    obs.subscribe({
      next: () => {
        this.toast.success(this.isEdition ? 'Thème modifié avec succès.' : 'Thème créé avec succès.');
        this.router.navigate(['/themes']);
      },
      error: (err) => {
        this.errorMsg = err?.error?.detail || err?.error?.message || "Erreur lors de l'enregistrement.";
        this.submitting = false;
      }
    });
  }

  annuler(): void {
    this.router.navigate(['/themes']);
  }
}
