import { Component, OnInit } from '@angular/core';
import { AdminService, UserDto } from '../../services/admin.service';
import { ToastService } from '../../shared/toast.service';
import { ConfirmService } from '../../shared/confirm.service';

@Component({
  selector: 'app-admin-users',
  templateUrl: './admin-users.component.html',
  styleUrls: ['./admin-users.component.css']
})
export class AdminUsersComponent implements OnInit {
  users: UserDto[] = [];
  loading = true;
  submitting = false;
  showForm = false;
  errorMsg = '';

  roles = ['ADMIN', 'ENCADREUR', 'ETUDIANT'];

  form = {
    email: '',
    password: '',
    role: 'ETUDIANT'
  };

  roleLabels: Record<string, string> = {
    ADMIN: 'Administrateur',
    ENCADREUR: 'Encadreur',
    ETUDIANT: 'Étudiant',
    USER: 'Utilisateur'
  };

  constructor(
    private adminService: AdminService,
    private toast: ToastService,
    private confirmService: ConfirmService
  ) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.loading = true;
    this.adminService.getUsers().subscribe({
      next: (data) => { this.users = data; this.loading = false; },
      error: () => { this.toast.error('Erreur lors du chargement des utilisateurs.'); this.loading = false; }
    });
  }

  toggleForm(): void {
    this.showForm = !this.showForm;
    this.errorMsg = '';
    if (!this.showForm) this.resetForm();
  }

  resetForm(): void {
    this.form = { email: '', password: '', role: 'ETUDIANT' };
    this.errorMsg = '';
  }

  creer(): void {
    if (this.submitting) return;
    this.submitting = true;
    this.errorMsg = '';
    this.adminService.createUser(this.form).subscribe({
      next: () => {
        this.toast.success('Compte créé avec succès.');
        this.submitting = false;
        this.showForm = false;
        this.resetForm();
        this.charger();
      },
      error: (err) => {
        this.errorMsg = err?.error?.detail || err?.error?.message || 'Erreur lors de la création.';
        this.submitting = false;
      }
    });
  }

  async supprimer(user: UserDto): Promise<void> {
    const ok = await this.confirmService.ask({
      title: 'Supprimer le compte',
      message: `Supprimer le compte de « ${user.email} » ?`,
      confirmLabel: 'Supprimer',
      danger: true
    });
    if (!ok) return;
    this.adminService.deleteUser(user.id).subscribe({
      next: () => { this.toast.success('Compte supprimé.'); this.charger(); },
      error: (err) => this.toast.error(err?.error?.detail || 'Erreur lors de la suppression.')
    });
  }

  roleLabel(role: string): string {
    return this.roleLabels[role] ?? role;
  }

  roleBadgeClass(role: string): string {
    const map: Record<string, string> = {
      ADMIN: 'badge-admin',
      ENCADREUR: 'badge-VALIDE',
      ETUDIANT: 'badge-EN_ATTENTE',
      USER: 'badge-REJETE'
    };
    return map[role] ?? '';
  }
}
