import { Component, inject } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-notification-banner',
  standalone: true,
  template: `
    @if (notification(); as msg) {
      <div class="toast" [class.toast--error]="msg.type === 'error'" [class.toast--success]="msg.type === 'success'" role="alert">
        <div class="toast__content">
          <span class="toast__tag">{{ msg.type === 'error' ? 'Regla / Precondición' : 'Operación Completada' }}</span>
          <p class="toast__text">{{ msg.text }}</p>
        </div>
        <button type="button" class="toast__close" (click)="dismiss()" aria-label="Cerrar notificación">×</button>
      </div>
    }
  `,
  styles: [
    `
      .toast {
        position: fixed;
        top: 1.25rem;
        right: 1.25rem;
        z-index: 1000;
        max-width: 440px;
        display: flex;
        align-items: flex-start;
        justify-content: space-between;
        gap: 1rem;
        padding: 0.9rem 1.1rem;
        border-radius: 12px;
        backdrop-filter: blur(12px);
        box-shadow: 0 18px 40px rgba(0, 0, 0, 0.45);
        border: 1px solid;
        animation: slideIn 0.2s ease-out;
      }

      .toast--success {
        background: rgba(6, 78, 59, 0.92);
        border-color: rgba(52, 211, 153, 0.45);
        color: #ecfdf5;
      }

      .toast--error {
        background: rgba(127, 29, 29, 0.94);
        border-color: rgba(248, 113, 113, 0.5);
        color: #fef2f2;
      }

      .toast__tag {
        display: block;
        font-size: 0.7rem;
        font-weight: 700;
        text-transform: uppercase;
        letter-spacing: 0.06em;
        opacity: 0.85;
        margin-bottom: 0.2rem;
      }

      .toast__text {
        margin: 0;
        font-size: 0.88rem;
        line-height: 1.4;
      }

      .toast__close {
        background: transparent;
        border: none;
        color: inherit;
        font-size: 1.3rem;
        line-height: 1;
        cursor: pointer;
        opacity: 0.75;
      }

      .toast__close:hover {
        opacity: 1;
      }

      @keyframes slideIn {
        from {
          opacity: 0;
          transform: translateY(-10px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }
    `,
  ],
})
export class NotificationBannerComponent {
  private readonly notificationService = inject(NotificationService);
  protected readonly notification = this.notificationService.notification;

  protected dismiss(): void {
    this.notificationService.clear();
  }
}
