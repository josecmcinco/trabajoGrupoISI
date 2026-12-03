package com.sigem.marcianos.repository;

import com.sigem.marcianos.domain.model.Aeronave;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AeronaveRepository extends JpaRepository<Aeronave, Long> {

    @EntityGraph(attributePaths = {"naveOrigen", "naveDestino", "pasajerosActuales"})
    List<Aeronave> findAllByOrderByIdAeronaveAsc();

    @EntityGraph(attributePaths = {"naveOrigen", "naveDestino", "pasajerosActuales"})
    Optional<Aeronave> findWithDetailsByIdAeronave(Long idAeronave);
}
