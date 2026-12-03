export type EstadoNaveNodriza = 'ACTIVA';
export type EstadoAeronave = 'EN_SERVICIO';
export type EstadoPasajero = 'DISPONIBLE' | 'ABORDO';
export type EstadoRevision = 'REGISTRADA';

export interface NaveNodriza {
  idNaveNodriza: number;
  nombre: string;
  estado: EstadoNaveNodriza;
}

export interface CrearNaveNodrizaRequest {
  nombre: string;
}

export interface PasajeroResumen {
  idPasajero: number;
  nombre: string;
  estado: EstadoPasajero;
}

export interface AeronaveResumen {
  idAeronave: number;
  nombre: string;
  maxMarcianos: number;
  nombreOrigen: string | null;
  nombreDestino: string | null;
  estado: EstadoAeronave;
}

export interface Aeronave {
  idAeronave: number;
  nombre: string;
  maxMarcianos: number;
  naveOrigen: NaveNodriza;
  naveDestino: NaveNodriza;
  numPasajerosActual: number;
  estado: EstadoAeronave;
  pasajerosActuales: PasajeroResumen[];
}

export interface CrearAeronaveRequest {
  nombre: string;
  maxMarcianos: number | null;
  idNaveOrigen: number | null;
  idNaveDestino: number | null;
}

export interface Pasajero {
  idPasajero: number;
  nombre: string;
  estado: EstadoPasajero;
  aeronaveActual: AeronaveResumen | null;
}

export interface CrearPasajeroRequest {
  nombre: string;
}

export interface Revision {
  idRevision: number;
  nombreRevisor: string;
  fecha: string;
  aeronaveRevisada: AeronaveResumen;
  estado: EstadoRevision;
  pasajerosRegistrados: PasajeroResumen[];
}

export interface CrearRevisionRequest {
  nombreRevisor: string;
  idAeronaveRevisada: number | null;
  fecha: string;
}

export interface ApiErrorResponse {
  status: number;
  error: string;
  message: string;
  path: string;
  timestamp: string;
}
