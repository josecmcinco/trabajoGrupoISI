package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.EstadoPasajero;
import com.sigem.marcianos.domain.model.Pasajero;

public record PasajeroDto(
        Long idPasajero,
        String nombre,
        EstadoPasajero estado,
        AeronaveResumenDto aeronaveActual) {

    public static PasajeroDto from(Pasajero entity) {
        AeronaveResumenDto aeronaveDto = entity.getAeronaveActual() != null
                ? new AeronaveResumenDto(
                        entity.getAeronaveActual().getIdAeronave(),
                        entity.getAeronaveActual().getNombre(),
                        entity.getAeronaveActual().getMaxMarcianos(),
                        null,
                        null,
                        entity.getAeronaveActual().getEstado())
                : null;
        return new PasajeroDto(
                entity.getIdPasajero(),
                entity.getNombre(),
                entity.getEstado(),
                aeronaveDto);
    }
}
