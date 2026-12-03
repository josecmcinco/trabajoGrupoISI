package com.sigem.marcianos.repository;

import com.sigem.marcianos.domain.model.Pasajero;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasajeroRepository extends JpaRepository<Pasajero, Long> {

    @EntityGraph(attributePaths = {"aeronaveActual"})
    List<Pasajero> findAllByOrderByIdPasajeroAsc();

    @EntityGraph(attributePaths = {"aeronaveActual", "aeronaveActual.pasajerosActuales"})
    Optional<Pasajero> findWithAeronaveByIdPasajero(Long idPasajero);

    @EntityGraph(attributePaths = {"aeronaveActual"})
    List<Pasajero> findByAeronaveActual_IdAeronaveOrderByIdPasajeroAsc(Long idAeronave);
}
