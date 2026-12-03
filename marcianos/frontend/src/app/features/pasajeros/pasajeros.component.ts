import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Aeronave, Pasajero } from '../../core/models/sigem.models';
import { NotificationService } from '../../core/services/notification.service';
import { SigemApiService } from '../../core/services/sigem-api.service';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';

@Component({
  selector: 'app-pasajeros',
  standalone: true,
  imports: [CommonModule, FormsModule, StatusBadgeComponent],
  templateUrl: './pasajeros.component.html',
})
export class PasajerosComponent implements OnInit {
  private readonly api = inject(SigemApiService);
  private readonly notifications = inject(NotificationService);

  protected readonly pasajeros = signal<Pasajero[]>([]);
  protected readonly aeronaves = signal<Aeronave[]>([]);
  protected readonly loading = signal(false);
  protected readonly submitting = signal(false);

  // Form for newPasajero
  protected nombre = '';

  // Selected target aeronave per passenger for subirAeronave
  protected seleccionAeronave: Record<number, number | null> = {};

  ngOnInit(): void {
    this.cargarDatos();
  }

  protected cargarDatos(): void {
    this.loading.set(true);
    forkJoin({
      pasajeros: this.api.consultarPasajeros(),
      aeronaves: this.api.consultarAeronaves(),
    }).subscribe({
      next: ({ pasajeros, aeronaves }) => {
        this.pasajeros.set(pasajeros);
        this.aeronaves.set(aeronaves);
        this.loading.set(false);
      },
      error: (err: Error) => {
        this.loading.set(false);
        this.notifications.showError(err.message);
      },
    });
  }

  protected crearPasajero(): void {
    this.submitting.set(true);
    this.api
      .newPasajero({
        nombre: this.nombre,
      })
      .subscribe({
        next: (creado) => {
          this.submitting.set(false);
          this.notifications.showSuccess(`Pasajero "${creado.nombre}" (#${creado.idPasajero}) registrado.`);
          this.nombre = '';
          this.cargarDatos();
        },
        error: (err: Error) => {
          this.submitting.set(false);
          this.notifications.showError(err.message);
        },
      });
  }

  protected subirAeronave(idPasajero: number): void {
    const idAeronave = this.seleccionAeronave[idPasajero] ?? null;
    this.api.subirAeronave(idPasajero, idAeronave as number).subscribe({
      next: (actualizado) => {
        this.notifications.showSuccess(
          `Pasajero #${actualizado.idPasajero} embarcado en aeronave #${actualizado.aeronaveActual?.idAeronave}.`
        );
        this.cargarDatos();
      },
      error: (err: Error) => this.notifications.showError(err.message),
    });
  }

  protected bajarAeronave(pasajero: Pasajero): void {
    if (!pasajero.aeronaveActual) {
      return;
    }
    this.api.bajarAeronave(pasajero.idPasajero, pasajero.aeronaveActual.idAeronave).subscribe({
      next: () => {
        this.notifications.showSuccess(`Pasajero #${pasajero.idPasajero} ha bajado de la aeronave.`);
        this.cargarDatos();
      },
      error: (err: Error) => this.notifications.showError(err.message),
    });
  }
}
