import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Aeronave,
  CrearAeronaveRequest,
  CrearNaveNodrizaRequest,
  CrearPasajeroRequest,
  CrearRevisionRequest,
  NaveNodriza,
  Pasajero,
  Revision,
} from '../models/sigem.models';

@Injectable({
  providedIn: 'root',
})
export class SigemApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  // NaveNodriza
  consultarNavesNodriza(): Observable<NaveNodriza[]> {
    return this.http.get<NaveNodriza[]>(`${this.baseUrl}/naves-nodriza`);
  }

  newNaveNodriza(request: CrearNaveNodrizaRequest): Observable<NaveNodriza> {
    return this.http.post<NaveNodriza>(`${this.baseUrl}/naves-nodriza`, request);
  }

  // Aeronave
  consultarAeronaves(): Observable<Aeronave[]> {
    return this.http.get<Aeronave[]>(`${this.baseUrl}/aeronaves`);
  }

  consultarPasajerosABordo(idAeronave: number): Observable<Pasajero[]> {
    return this.http.get<Pasajero[]>(`${this.baseUrl}/aeronaves/${idAeronave}/pasajeros`);
  }

  newAeronave(request: CrearAeronaveRequest): Observable<Aeronave> {
    return this.http.post<Aeronave>(`${this.baseUrl}/aeronaves`, request);
  }

  asignarPasajero(idAeronave: number, idPasajero: number): Observable<Aeronave> {
    return this.http.post<Aeronave>(
      `${this.baseUrl}/aeronaves/${idAeronave}/asignar-pasajero`,
      { idPasajero }
    );
  }

  bajarPasajero(idAeronave: number, idPasajero: number): Observable<Aeronave> {
    return this.http.post<Aeronave>(
      `${this.baseUrl}/aeronaves/${idAeronave}/bajar-pasajero`,
      { idPasajero }
    );
  }

  // Pasajero
  consultarPasajeros(): Observable<Pasajero[]> {
    return this.http.get<Pasajero[]>(`${this.baseUrl}/pasajeros`);
  }

  newPasajero(request: CrearPasajeroRequest): Observable<Pasajero> {
    return this.http.post<Pasajero>(`${this.baseUrl}/pasajeros`, request);
  }

  subirAeronave(idPasajero: number, idAeronave: number): Observable<Pasajero> {
    return this.http.post<Pasajero>(
      `${this.baseUrl}/pasajeros/${idPasajero}/subir-aeronave`,
      { idAeronave }
    );
  }

  bajarAeronave(idPasajero: number, idAeronave: number): Observable<Pasajero> {
    return this.http.post<Pasajero>(
      `${this.baseUrl}/pasajeros/${idPasajero}/bajar-aeronave`,
      { idAeronave }
    );
  }

  // Revision
  consultarHistoricoRevisiones(): Observable<Revision[]> {
    return this.http.get<Revision[]>(`${this.baseUrl}/revisiones`);
  }

  newRevision(request: CrearRevisionRequest): Observable<Revision> {
    return this.http.post<Revision>(`${this.baseUrl}/revisiones`, request);
  }
}
