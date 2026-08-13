import { Component, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { ConfirmService, ConfirmState } from './confirm.service';

@Component({
  selector: 'app-confirm-dialog',
  template: `
    <div class="modal-backdrop" *ngIf="state?.visible" (click)="cancel()"></div>
    <div class="modal" *ngIf="state?.visible" role="dialog" aria-modal="true">
      <h3 class="modal__title">{{ state?.title }}</h3>
      <p class="modal__message">{{ state?.message }}</p>
      <div class="modal__actions">
        <button type="button" class="btn btn-secondary" (click)="cancel()">{{ state?.cancelLabel }}</button>
        <button type="button" class="btn" [class.btn-danger]="state?.danger" [class.btn-primary]="!state?.danger" (click)="confirm()">
          {{ state?.confirmLabel }}
        </button>
      </div>
    </div>
  `
})
export class ConfirmDialogComponent implements OnDestroy {
  state: ConfirmState | null = null;
  private sub?: Subscription;

  constructor(private confirmService: ConfirmService) {
    this.sub = this.confirmService.state$.subscribe(s => this.state = s);
  }

  confirm(): void {
    if (this.state) this.confirmService.respond(true, this.state);
  }

  cancel(): void {
    if (this.state) this.confirmService.respond(false, this.state);
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }
}
