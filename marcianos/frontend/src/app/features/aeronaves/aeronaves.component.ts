import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Aeronave, NaveNodriza, Pasajero } from '../../core/models/sigem.models';
import { NotificationService } from '../../core/services/notification.service';
import { SigemApiService } from '../../core/services/sigem-api.service';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';

@Component({
  selector: 'app-aeronaves',
  standalone: true,
  imports: [CommonModule, FormsModule, StatusBadgeComponent],
  templateUrl: './aeronaves.component.html',
  styleUrl: './aeronaves.component.scss',
})
export class AeronavesComponent implements OnInit {
  private readonly api = inject(SigemApiService);
  private readonly notifications = inject(NotificationService);

  protected readonly naves = signal<NaveNodriza[]>([]);
  protected readonly aeronaves = signal<Aeronave[]>([]);
  protected readonly pasajeros = signal<Pasajero[]>([]);
  protected readonly selectedAeronaveId = signal<number | null>(null);
  protected readonly pasajerosABordo = signal<Pasajero[]>([]);
  protected readonly loading = signal(false);
  protected readonly submitting = signal(false);

  protected readonly selectedAeronave = computed(
    () => this.aeronaves().find((a) => a.idAeronave === this.selectedAeronaveId()) ?? null
  );

  // Form fields for newAeronave
  protected nombre = '';
  protected maxMarcianos: number | null = null;
  protected idNaveOrigen: number | null = null;
  protected idNaveDestino: number | null = null;

  // Form field for asignarPasajero
  protected idPasajeroAAsignar: number | null = null;

  ngOnInit(): void {
    this.cargarDatos();
  }

  protected cargarDatos(): void {
    this.loading.set(true);
    forkJoin({
      naves: this.api.consultarNavesNodriza(),
      aeronaves: this.api.consultarAeronaves(),
      pasajeros: this.api.consultarPasajeros(),
    }).subscribe({
      next: ({ naves, aeronaves, pasajeros }) => {
        this.naves.set(naves);
        this.aeronaves.set(aeronaves);
        this.pasajeros.set(pasajeros);
        this.loading.set(false);
        const currentSelected = this.selectedAeronaveId();
        if (currentSelected !== null) {
          this.cargarPasajerosABordo(currentSelected);
        }
      },
      error: (err: Error) => {
        this.loading.set(false);
        this.notifications.showError(err.message);
      },
    });
  }

  protected crearAeronave(): void {
    this.submitting.set(true);
    this.api
      .newAeronave({
        nombre: this.nombre,
        maxMarcianos: this.maxMarcianos,
        idNaveOrigen: this.idNaveOrigen,
        idNaveDestino: this.idNaveDestino,
      })
      .subscribe({
        next: (creada) => {
          this.submitting.set(false);
          this.notifications.showSuccess(`Aeronave "${creada.nombre}" (#${creada.idAeronave}) registrada.`);
          this.nombre = '';
          this.maxMarcianos = null;
          this.idNaveOrigen = null;
          this.idNaveDestino = null;
          this.cargarDatos();
        },
        error: (err: Error) => {
          this.submitting.set(false);
          this.notifications.showError(err.message);
        },
      });
  }

  protected seleccionarAeronave(idAeronave: number): void {
    this.selectedAeronaveId.set(idAeronave);
    this.idPasajeroAAsignar = null;
    this.cargarPasajerosABordo(idAeronave);
  }

  protected cargarPasajerosABordo(idAeronave: number): void {
    this.api.consultarPasajerosABordo(idAeronave).subscribe({
      next: (lista) => this.pasajerosABordo.set(lista),
      error: (err: Error) => this.notifications.showError(err.message),
    });
  }

  protected asignarPasajero(): void {
    const idAeronave = this.selectedAeronaveId();
    if (idAeronave === null) {
      return;
    }
    this.api.asignarPasajero(idAeronave, this.idPasajeroAAsignar as number).subscribe({
      next: () => {
        this.notifications.showSuccess('Pasajero asignado a la aeronave correctamente.');
        this.idPasajeroAAsignar = null;
        this.cargarDatos();
      },
      error: (err: Error) => this.notifications.showError(err.message),
    });
  }

  protected bajarPasajero(idPasajero: number): void {
    const idAeronave = this.selectedAeronaveId();
    if (idAeronave === null) {
      return;
    }
    this.api.bajarPasajero(idAeronave, idPasajero).subscribe({
      next: () => {
        this.notifications.showSuccess('Pasajero desembarcado de la aeronave.');
        this.cargarDatos();
      },
      error: (err: Error) => this.notifications.showError(err.message),
    });
  }
}
