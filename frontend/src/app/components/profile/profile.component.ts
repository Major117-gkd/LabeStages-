import { Component, OnInit } from '@angular/core';
import { ProfileService, ProfileResponse } from '../../services/profile.service';
import { ToastService } from '../../shared/toast.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  profile: ProfileResponse | null = null;
  loading = true;

  // Forms
  infoForm = { nom: '', prenom: '', specialite: '' };
  pwdForm = { oldPassword: '', newPassword: '', confirmPassword: '' };

  infoSubmitting = false;
  pwdSubmitting = false;
  pwdError = '';

  constructor(
    private profileService: ProfileService,
    private toast: ToastService
  ) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.profileService.getProfile().subscribe({
      next: (data) => {
        this.profile = data;
        this.infoForm.nom = data.nom || '';
        this.infoForm.prenom = data.prenom || '';
        this.infoForm.specialite = data.specialite || '';
        this.loading = false;
      },
      error: () => {
        this.toast.error('Impossible de charger votre profil.');
        this.loading = false;
      }
    });
  }

  updateInfo(): void {
    if (this.infoSubmitting) return;
    this.infoSubmitting = true;
    this.profileService.updateInfo(this.infoForm).subscribe({
      next: (data) => {
        this.profile = data;
        this.toast.success('Vos informations ont été mises à jour.');
        this.infoSubmitting = false;
      },
      error: (err) => {
        this.toast.error(err?.error?.detail || 'Erreur lors de la mise à jour.');
        this.infoSubmitting = false;
      }
    });
  }

  updatePassword(): void {
    if (this.pwdSubmitting) return;
    this.pwdError = '';

    if (this.pwdForm.newPassword !== this.pwdForm.confirmPassword) {
      this.pwdError = 'Les nouveaux mots de passe ne correspondent pas.';
      return;
    }
    if (this.pwdForm.newPassword.length < 6) {
      this.pwdError = 'Le mot de passe doit faire au moins 6 caractères.';
      return;
    }

    this.pwdSubmitting = true;
    this.profileService.updatePassword({
      oldPassword: this.pwdForm.oldPassword,
      newPassword: this.pwdForm.newPassword
    }).subscribe({
      next: () => {
        this.toast.success('Mot de passe modifié avec succès.');
        this.pwdForm = { oldPassword: '', newPassword: '', confirmPassword: '' };
        this.pwdSubmitting = false;
      },
      error: (err) => {
        this.pwdError = err?.error?.detail || err?.error?.message || 'Erreur lors du changement de mot de passe.';
        this.pwdSubmitting = false;
      }
    });
  }

  getInitials(): string {
    if (this.profile?.prenom && this.profile?.nom) {
      return (this.profile.prenom.charAt(0) + this.profile.nom.charAt(0)).toUpperCase();
    }
    if (this.profile?.nom) return this.profile.nom.charAt(0).toUpperCase();
    if (this.profile?.email) return this.profile.email.charAt(0).toUpperCase();
    return 'U';
  }

  getRoleLabel(): string {
    const role = this.profile?.role;
    if (role === 'ADMIN') return 'Administrateur';
    if (role === 'ENCADREUR') return 'Encadreur';
    if (role === 'ETUDIANT') return 'Étudiant';
    return role || 'Utilisateur';
  }
}
