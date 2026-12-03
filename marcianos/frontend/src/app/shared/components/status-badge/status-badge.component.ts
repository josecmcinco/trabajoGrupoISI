import { Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  template: `<span class="badge" [class]="variantClass()">{{ label() }}</span>`,
  styles: [
    `
      .badge {
        display: inline-flex;
        align-items: center;
        gap: 0.35rem;
        padding: 0.22rem 0.65rem;
        border-radius: 9999px;
        font-size: 0.72rem;
        font-weight: 700;
        letter-spacing: 0.04em;
        text-transform: uppercase;
        border: 1px solid transparent;
      }

      .badge--active {
        background: rgba(16, 185, 129, 0.14);
        color: #34d399;
        border-color: rgba(16, 185, 129, 0.32);
      }

      .badge--info {
        background: rgba(56, 189, 248, 0.14);
        color: #38bdf8;
        border-color: rgba(56, 189, 248, 0.32);
      }

      .badge--warn {
        background: rgba(245, 158, 11, 0.14);
        color: #fbbf24;
        border-color: rgba(245, 158, 11, 0.32);
      }

      .badge--purple {
        background: rgba(168, 85, 247, 0.14);
        color: #c084fc;
        border-color: rgba(168, 85, 247, 0.32);
      }
    `,
  ],
})
export class StatusBadgeComponent {
  readonly status = input.required<string>();

  protected readonly label = computed(() => {
    switch (this.status()) {
      case 'ACTIVA':
        return 'Activa';
      case 'EN_SERVICIO':
        return 'En Servicio';
      case 'DISPONIBLE':
        return 'Disponible';
      case 'ABORDO':
        return 'A Bordo';
      case 'REGISTRADA':
        return 'Registrada';
      default:
        return this.status();
    }
  });

  protected readonly variantClass = computed(() => {
    switch (this.status()) {
      case 'ACTIVA':
      case 'EN_SERVICIO':
        return 'badge--active';
      case 'ABORDO':
        return 'badge--warn';
      case 'REGISTRADA':
        return 'badge--purple';
      default:
        return 'badge--info';
    }
  });
}
