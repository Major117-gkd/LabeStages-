import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

export interface ConfirmOptions {
  title: string;
  message: string;
  confirmLabel?: string;
  cancelLabel?: string;
  danger?: boolean;
}

export interface ConfirmState extends ConfirmOptions {
  visible: boolean;
  resolve?: (value: boolean) => void;
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  private readonly stateSubject = new Subject<ConfirmState>();
  readonly state$ = this.stateSubject.asObservable();

  ask(options: ConfirmOptions): Promise<boolean> {
    return new Promise(resolve => {
      this.stateSubject.next({
        ...options,
        confirmLabel: options.confirmLabel || 'Confirmer',
        cancelLabel: options.cancelLabel || 'Annuler',
        visible: true,
        resolve
      });
    });
  }

  respond(result: boolean, state: ConfirmState): void {
    state.resolve?.(result);
    this.stateSubject.next({ ...state, visible: false });
  }
}
