import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { DragDropModule } from '@angular/cdk/drag-drop';
import { AppComponent } from './app.component';
import { jwtInterceptor } from './interceptors/jwt.interceptor';

import { DashboardComponent } from './components/dashboard/dashboard.component';

import { EtudiantListComponent } from './components/etudiants/etudiant-list.component';
import { EtudiantFormComponent } from './components/etudiants/etudiant-form.component';

import { EncadreurListComponent } from './components/encadreurs/encadreur-list.component';
import { EncadreurFormComponent } from './components/encadreurs/encadreur-form.component';

import { ThemeListComponent } from './components/themes/theme-list.component';
import { ThemeFormComponent } from './components/themes/theme-form.component';
import { ThemeKanbanComponent } from './components/themes/theme-kanban.component';

import { ToastContainerComponent } from './shared/toast-container.component';
import { ConfirmDialogComponent } from './shared/confirm-dialog.component';
import { LoginComponent } from './components/login/login.component';
import { ChatbotComponent } from './components/chatbot/chatbot.component';
import { AdminUsersComponent } from './components/admin/admin-users.component';
import { ProfileComponent } from './components/profile/profile.component';

@NgModule({
  declarations: [
    AppComponent,
    DashboardComponent,
    EtudiantListComponent,
    EtudiantFormComponent,
    EncadreurListComponent,
    EncadreurFormComponent,
    ThemeListComponent,
    ThemeFormComponent,
    ToastContainerComponent,
    ConfirmDialogComponent,
    LoginComponent,
    ChatbotComponent,
    AdminUsersComponent,
    ProfileComponent,
    ThemeKanbanComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    ReactiveFormsModule,
    FormsModule,
    DragDropModule
  ],
  providers: [
    provideHttpClient(withInterceptors([jwtInterceptor]))
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
