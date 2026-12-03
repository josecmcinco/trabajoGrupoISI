package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.Aeronave;
import com.sigem.marcianos.domain.model.EstadoAeronave;
import java.util.Comparator;
import java.util.List;

public record AeronaveDto(
        Long idAeronave,
        String nombre,
        Integer maxMarcianos,
        NaveNodrizaDto naveOrigen,
        NaveNodrizaDto naveDestino,
        int numPasajerosActual,
        EstadoAeronave estado,
        List<PasajeroResumenDto> pasajerosActuales) {

    public static AeronaveDto from(Aeronave entity) {
        List<PasajeroResumenDto> pasajeros = entity.getPasajerosActuales().stream()
                .sorted(Comparator.comparing(p -> p.getIdPasajero()))
                .map(PasajeroResumenDto::from)
                .toList();
        return new AeronaveDto(
                entity.getIdAeronave(),
                entity.getNombre(),
                entity.getMaxMarcianos(),
                NaveNodrizaDto.from(entity.getNaveOrigen()),
                NaveNodrizaDto.from(entity.getNaveDestino()),
                entity.getNumPasajerosActual(),
                entity.getEstado(),
                pasajeros);
    }
}
