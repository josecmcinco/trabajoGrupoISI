import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Aeronave, NaveNodriza, Pasajero, Revision } from '../../core/models/sigem.models';
import { NotificationService } from '../../core/services/notification.service';
import { SigemApiService } from '../../core/services/sigem-api.service';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, StatusBadgeComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly api = inject(SigemApiService);
  private readonly notifications = inject(NotificationService);

  protected readonly naves = signal<NaveNodriza[]>([]);
  protected readonly aeronaves = signal<Aeronave[]>([]);
  protected readonly pasajeros = signal<Pasajero[]>([]);
  protected readonly revisiones = signal<Revision[]>([]);
  protected readonly loading = signal(false);

  protected readonly pasajerosABordoCount = computed(
    () => this.pasajeros().filter((p) => p.estado === 'ABORDO').length
  );

  protected readonly capacidadTotal = computed(() =>
    this.aeronaves().reduce((acc, a) => acc + a.maxMarcianos, 0)
  );

  ngOnInit(): void {
    this.cargarResumen();
  }

  protected cargarResumen(): void {
    this.loading.set(true);
    forkJoin({
      naves: this.api.consultarNavesNodriza(),
      aeronaves: this.api.consultarAeronaves(),
      pasajeros: this.api.consultarPasajeros(),
      revisiones: this.api.consultarHistoricoRevisiones(),
    }).subscribe({
      next: ({ naves, aeronaves, pasajeros, revisiones }) => {
        this.naves.set(naves);
        this.aeronaves.set(aeronaves);
        this.pasajeros.set(pasajeros);
        this.revisiones.set(revisiones);
        this.loading.set(false);
      },
      error: (err: Error) => {
        this.loading.set(false);
        this.notifications.showError(err.message);
      },
    });
  }

  protected ocupacionPorcentaje(aeronave: Aeronave): number {
    if (aeronave.maxMarcianos <= 0) {
      return 0;
    }
    return Math.min(100, Math.round((aeronave.numPasajerosActual / aeronave.maxMarcianos) * 100));
  }
}
