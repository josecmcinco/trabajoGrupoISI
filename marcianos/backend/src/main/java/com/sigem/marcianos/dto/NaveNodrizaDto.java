package com.sigem.marcianos.dto;

import com.sigem.marcianos.domain.model.EstadoNaveNodriza;
import com.sigem.marcianos.domain.model.NaveNodriza;

public record NaveNodrizaDto(
        Long idNaveNodriza,
        String nombre,
        EstadoNaveNodriza estado) {

    public static NaveNodrizaDto from(NaveNodriza entity) {
        return new NaveNodrizaDto(
                entity.getIdNaveNodriza(),
                entity.getNombre(),
                entity.getEstado());
    }
}
