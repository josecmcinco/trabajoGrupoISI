package com.sigem.marcianos.dto;

import java.time.LocalDate;

public record CrearRevisionRequest(
        String nombreRevisor,
        Long idAeronaveRevisada,
        LocalDate fecha) {
}
