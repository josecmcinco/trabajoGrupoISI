import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { Aeronave, Revision } from '../../core/models/sigem.models';
import { NotificationService } from '../../core/services/notification.service';
import { SigemApiService } from '../../core/services/sigem-api.service';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';

@Component({
  selector: 'app-revisiones',
  standalone: true,
  imports: [CommonModule, FormsModule, StatusBadgeComponent],
  templateUrl: './revisiones.component.html',
  styleUrl: './revisiones.component.scss',
})
export class RevisionesComponent implements OnInit {
  private readonly api = inject(SigemApiService);
  private readonly notifications = inject(NotificationService);

  protected readonly revisiones = signal<Revision[]>([]);
  protected readonly aeronaves = signal<Aeronave[]>([]);
  protected readonly loading = signal(false);
  protected readonly submitting = signal(false);

  protected nombreRevisor = '';
  protected idAeronaveRevisada: number | null = null;
  protected fecha = new Date().toISOString().slice(0, 10);

  ngOnInit(): void {
    this.cargarDatos();
  }

  protected cargarDatos(): void {
    this.loading.set(true);
    forkJoin({
      revisiones: this.api.consultarHistoricoRevisiones(),
      aeronaves: this.api.consultarAeronaves(),
    }).subscribe({
      next: ({ revisiones, aeronaves }) => {
        this.revisiones.set(revisiones);
        this.aeronaves.set(aeronaves);
        this.loading.set(false);
      },
      error: (err: Error) => {
        this.loading.set(false);
        this.notifications.showError(err.message);
      },
    });
  }

  protected registrarRevision(): void {
    this.submitting.set(true);
    this.api
      .newRevision({
        nombreRevisor: this.nombreRevisor,
        idAeronaveRevisada: this.idAeronaveRevisada,
        fecha: this.fecha,
      })
      .subscribe({
        next: (creada) => {
          this.submitting.set(false);
          this.notifications.showSuccess(
            `Revisión #${creada.idRevision} registrada (${creada.pasajerosRegistrados.length} pasajeros capturados en instantánea).`
          );
          this.nombreRevisor = '';
          this.idAeronaveRevisada = null;
          this.cargarDatos();
        },
        error: (err: Error) => {
          this.submitting.set(false);
          this.notifications.showError(err.message);
        },
      });
  }
}
