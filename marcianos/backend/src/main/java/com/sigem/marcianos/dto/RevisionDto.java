package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.EstadoRevision;
import com.sigem.marcianos.domain.model.Revision;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record RevisionDto(
        Long idRevision,
        String nombreRevisor,
        LocalDate fecha,
        AeronaveResumenDto aeronaveRevisada,
        EstadoRevision estado,
        List<PasajeroResumenDto> pasajerosRegistrados) {

    public static RevisionDto from(Revision entity) {
        List<PasajeroResumenDto> snapshot = entity.getPasajerosRegistrados().stream()
                .sorted(Comparator.comparing(p -> p.getIdPasajero()))
                .map(PasajeroResumenDto::from)
                .toList();
        return new RevisionDto(
                entity.getIdRevision(),
                entity.getNombreRevisor(),
                entity.getFecha(),
                AeronaveResumenDto.from(entity.getAeronaveRevisada()),
                entity.getEstado(),
                snapshot);
    }
}
