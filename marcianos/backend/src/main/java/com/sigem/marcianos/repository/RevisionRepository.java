package com.sigem.marcianos.repository;

import com.sigem.marcianos.domain.model.Revision;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevisionRepository extends JpaRepository<Revision, Long> {

    boolean existsByAeronaveRevisada_IdAeronaveAndFecha(Long idAeronave, LocalDate fecha);

    @EntityGraph(attributePaths = {
        "aeronaveRevisada",
        "aeronaveRevisada.naveOrigen",
        "aeronaveRevisada.naveDestino",
        "pasajerosRegistrados"
    })
    List<Revision> findAllByOrderByFechaDescIdRevisionDesc();
}
