package com.sigem.marcianos.domain.model;

/**
 * Dynamic Model (DTE) states for Pasajero.
 * Initial state on creation (newPasajero): DISPONIBLE.
 * Transitions:
 *   DISPONIBLE --[subirAeronave]--> ABORDO
 *   ABORDO     --[bajarAeronave]--> DISPONIBLE
 */
public enum EstadoPasajero {
    DISPONIBLE,
    ABORDO
}
