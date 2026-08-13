import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EtudiantService } from '../../services/etudiant.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-etudiant-form',
  templateUrl: './etudiant-form.component.html'
})
export class EtudiantFormComponent implements OnInit {
  form: FormGroup;
  isEdition = false;
  etudiantId: number | null = null;
  errorMsg = '';
  submitting = false;

  constructor(
    private fb: FormBuilder,
    private etudiantService: EtudiantService,
    private route: ActivatedRoute,
    private router: Router,
    private toast: ToastService
  ) {
    this.form = this.fb.group({
      matricule: ['', [Validators.required, Validators.minLength(3)]],
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      niveau: ['L3', Validators.required]
    });
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEdition = true;
      this.etudiantId = +idParam;
      this.etudiantService.getById(this.etudiantId).subscribe({
        next: (e) => this.form.patchValue(e),
        error: () => this.errorMsg = "Impossible de charger l'étudiant."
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

    const obs = this.isEdition && this.etudiantId
      ? this.etudiantService.update(this.etudiantId, payload)
      : this.etudiantService.create(payload);

    obs.subscribe({
      next: () => {
        this.toast.success(this.isEdition ? 'Étudiant modifié avec succès.' : 'Étudiant créé avec succès.');
        this.router.navigate(['/etudiants']);
      },
      error: (err) => {
        this.errorMsg = err?.error?.detail || err?.error?.message || "Erreur lors de l'enregistrement.";
        this.submitting = false;
      }
    });
  }

  annuler(): void {
    this.router.navigate(['/etudiants']);
  }
}
