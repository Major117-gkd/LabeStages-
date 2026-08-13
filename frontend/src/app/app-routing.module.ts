import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { DashboardComponent } from './components/dashboard/dashboard.component';
import { EtudiantListComponent } from './components/etudiants/etudiant-list.component';
import { EtudiantFormComponent } from './components/etudiants/etudiant-form.component';
import { EncadreurListComponent } from './components/encadreurs/encadreur-list.component';
import { EncadreurFormComponent } from './components/encadreurs/encadreur-form.component';
import { ThemeListComponent } from './components/themes/theme-list.component';
import { ThemeFormComponent } from './components/themes/theme-form.component';
import { LoginComponent } from './components/login/login.component';
import { AdminUsersComponent } from './components/admin/admin-users.component';
import { ProfileComponent } from './components/profile/profile.component';
import { ThemeKanbanComponent } from './components/themes/theme-kanban.component';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';

const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },

  // Accessible à tous les utilisateurs authentifiés
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'profil', component: ProfileComponent, canActivate: [authGuard] },

  // ADMIN only : gestion des étudiants
  { path: 'etudiants',               component: EtudiantListComponent, canActivate: [roleGuard('ADMIN')] },
  { path: 'etudiants/nouveau',       component: EtudiantFormComponent,  canActivate: [roleGuard('ADMIN')] },
  { path: 'etudiants/:id/modifier',  component: EtudiantFormComponent,  canActivate: [roleGuard('ADMIN')] },

  // ADMIN only : gestion des encadreurs
  { path: 'encadreurs',              component: EncadreurListComponent, canActivate: [roleGuard('ADMIN')] },
  { path: 'encadreurs/nouveau',      component: EncadreurFormComponent,  canActivate: [roleGuard('ADMIN')] },
  { path: 'encadreurs/:id/modifier', component: EncadreurFormComponent,  canActivate: [roleGuard('ADMIN')] },

  // ADMIN + ENCADREUR + ETUDIANT : gestion des thèmes
  { path: 'themes',                  component: ThemeListComponent,     canActivate: [roleGuard('ADMIN', 'ENCADREUR', 'ETUDIANT')] },
  { path: 'themes/nouveau',          component: ThemeFormComponent,      canActivate: [roleGuard('ADMIN', 'ENCADREUR', 'ETUDIANT')] },
  { path: 'themes/:id/modifier',     component: ThemeFormComponent,      canActivate: [roleGuard('ADMIN', 'ENCADREUR', 'ETUDIANT')] },
  { path: 'themes/:id/kanban',       component: ThemeKanbanComponent,    canActivate: [roleGuard('ADMIN', 'ENCADREUR', 'ETUDIANT')] },

  // ADMIN only : gestion des comptes
  { path: 'admin/utilisateurs', component: AdminUsersComponent, canActivate: [roleGuard('ADMIN')] },

  { path: '**', redirectTo: 'dashboard' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
