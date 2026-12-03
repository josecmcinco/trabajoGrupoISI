import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NaveNodriza } from '../../core/models/sigem.models';
import { NotificationService } from '../../core/services/notification.service';
import { SigemApiService } from '../../core/services/sigem-api.service';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';

@Component({
  selector: 'app-naves-nodriza',
  standalone: true,
  imports: [CommonModule, FormsModule, StatusBadgeComponent],
  templateUrl: './naves-nodriza.component.html',
})
export class NavesNodrizaComponent implements OnInit {
  private readonly api = inject(SigemApiService);
  private readonly notifications = inject(NotificationService);

  protected readonly naves = signal<NaveNodriza[]>([]);
  protected readonly loading = signal(false);
  protected readonly submitting = signal(false);

  protected nombre = '';

  ngOnInit(): void {
    this.cargarNaves();
  }

  protected cargarNaves(): void {
    this.loading.set(true);
    this.api.consultarNavesNodriza().subscribe({
      next: (data) => {
        this.naves.set(data);
        this.loading.set(false);
      },
      error: (err: Error) => {
        this.loading.set(false);
        this.notifications.showError(err.message);
      },
    });
  }

  protected crearNaveNodriza(): void {
    this.submitting.set(true);
    this.api
      .newNaveNodriza({
        nombre: this.nombre,
      })
      .subscribe({
        next: (creada) => {
          this.submitting.set(false);
          this.notifications.showSuccess(`Nave nodriza "${creada.nombre}" (#${creada.idNaveNodriza}) creada.`);
          this.nombre = '';
          this.cargarNaves();
        },
        error: (err: Error) => {
          this.submitting.set(false);
          this.notifications.showError(err.message);
        },
      });
  }
}
