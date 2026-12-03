package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.Aeronave;
import com.sigem.marcianos.domain.model.EstadoAeronave;

public record AeronaveResumenDto(
        Long idAeronave,
        String nombre,
        Integer maxMarcianos,
        String nombreOrigen,
        String nombreDestino,
        EstadoAeronave estado) {

    public static AeronaveResumenDto from(Aeronave aeronave) {
        return new AeronaveResumenDto(
                aeronave.getIdAeronave(),
                aeronave.getNombre(),
                aeronave.getMaxMarcianos(),
                aeronave.getNaveOrigen().getNombre(),
                aeronave.getNaveDestino().getNombre(),
                aeronave.getEstado());
    }
}
