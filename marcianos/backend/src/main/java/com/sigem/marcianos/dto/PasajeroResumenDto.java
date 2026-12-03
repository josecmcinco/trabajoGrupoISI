package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.EstadoPasajero;
import com.sigem.marcianos.domain.model.Pasajero;

public record PasajeroResumenDto(
        Long idPasajero,
        String nombre,
        EstadoPasajero estado) {

    public static PasajeroResumenDto from(Pasajero pasajero) {
        return new PasajeroResumenDto(
                pasajero.getIdPasajero(),
                pasajero.getNombre(),
                pasajero.getEstado());
    }
}
