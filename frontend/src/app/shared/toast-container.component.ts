import { Component } from '@angular/core';
import { ToastService, Toast } from './toast.service';

@Component({
  selector: 'app-toast-container',
  template: `
    <div class="toast-container" aria-live="polite">
      <div *ngFor="let t of toasts" class="toast toast--{{ t.type }}" (click)="dismiss(t.id)">
        <span class="toast__icon" aria-hidden="true">{{ t.type === 'success' ? '✓' : '!' }}</span>
        <span>{{ t.message }}</span>
      </div>
    </div>
  `
})
export class ToastContainerComponent {
  toasts: Toast[] = [];

  constructor(private toastService: ToastService) {
    this.toastService.toasts$.subscribe(list => this.toasts = list);
  }

  dismiss(id: number): void {
    this.toastService.dismiss(id);
  }
}
