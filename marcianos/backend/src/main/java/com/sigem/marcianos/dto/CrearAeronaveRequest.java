package com.sigem.marcianos.dto;

public record CrearAeronaveRequest(
        String nombre,
        Integer maxMarcianos,
        Long idNaveOrigen,
        Long idNaveDestino) {
}
