import { Injectable, signal } from '@angular/core';

export interface NotificationMessage {
  id: number;
  type: 'success' | 'error';
  text: string;
}

@Injectable({
  providedIn: 'root',
})
export class NotificationService {
  private nextId = 1;
  private readonly currentSignal = signal<NotificationMessage | null>(null);
  readonly notification = this.currentSignal.asReadonly();

  showSuccess(text: string): void {
    this.show('success', text);
  }

  showError(text: string): void {
    this.show('error', text);
  }

  clear(): void {
    this.currentSignal.set(null);
  }

  private show(type: 'success' | 'error', text: string): void {
    const id = this.nextId++;
    this.currentSignal.set({ id, type, text });
    setTimeout(() => {
      if (this.currentSignal()?.id === id) {
        this.currentSignal.set(null);
      }
    }, 6500);
  }
}
