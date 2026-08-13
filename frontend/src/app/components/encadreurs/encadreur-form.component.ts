import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EncadreurService } from '../../services/encadreur.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-encadreur-form',
  templateUrl: './encadreur-form.component.html'
})
export class EncadreurFormComponent implements OnInit {
  form: FormGroup;
  isEdition = false;
  encadreurId: number | null = null;
  errorMsg = '';
  submitting = false;

  constructor(
    private fb: FormBuilder,
    private encadreurService: EncadreurService,
    private route: ActivatedRoute,
    private router: Router,
    private toast: ToastService
  ) {
    this.form = this.fb.group({
      nom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      specialite: ['', Validators.required],
      disponibilite: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdition = true;
      this.encadreurId = +idParam;
      this.encadreurService.getById(this.encadreurId).subscribe({
        next: (en) => this.form.patchValue(en),
        error: () => this.errorMsg = "Impossible de charger l'encadreur."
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
    const payload = this.form.value;

    const obs = this.isEdition && this.encadreurId
      ? this.encadreurService.update(this.encadreurId, payload)
      : this.encadreurService.create(payload);

    obs.subscribe({
      next: () => {
        this.toast.success(this.isEdition ? 'Encadreur modifié avec succès.' : 'Encadreur créé avec succès.');
        this.router.navigate(['/encadreurs']);
      },
      error: (err) => {
        this.errorMsg = err?.error?.detail || err?.error?.message || "Erreur lors de l'enregistrement.";
        this.submitting = false;
      }
    });
  }

  annuler(): void {
    this.router.navigate(['/encadreurs']);
  }
}
