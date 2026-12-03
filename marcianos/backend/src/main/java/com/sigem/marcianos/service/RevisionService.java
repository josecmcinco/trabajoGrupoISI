package com.sigem.marcianos.service;

import com.sigem.marcianos.domain.model.Aeronave;
import com.sigem.marcianos.domain.model.Revision;
import com.sigem.marcianos.dto.CrearRevisionRequest;
import com.sigem.marcianos.dto.RevisionDto;
import com.sigem.marcianos.repository.AeronaveRepository;
import com.sigem.marcianos.repository.RevisionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Revision (OO-Method services: newRevision, consultarHistoricoRevisiones).
 */
@Service
@Transactional(readOnly = true)
public class RevisionService {

    private final RevisionRepository revisionRepository;
    private final AeronaveRepository aeronaveRepository;

    public RevisionService(RevisionRepository revisionRepository, AeronaveRepository aeronaveRepository) {
        this.revisionRepository = revisionRepository;
        this.aeronaveRepository = aeronaveRepository;
    }

    @Transactional
    public RevisionDto newRevision(CrearRevisionRequest request) {
        String nombreRevisor = request != null ? request.nombreRevisor() : null;
        Long idAeronave = request != null ? request.idAeronaveRevisada() : null;
        LocalDate fecha = request != null ? request.fecha() : null;

        Aeronave aeronave = idAeronave != null
                ? aeronaveRepository.findWithDetailsByIdAeronave(idAeronave).orElse(null)
                : null;
        boolean existeRevisionEnFecha = aeronave != null
                && fecha != null
                && revisionRepository.existsByAeronaveRevisada_IdAeronaveAndFecha(idAeronave, fecha);

        Revision revision = Revision.newRevision(
                nombreRevisor,
                aeronave,
                fecha,
                existeRevisionEnFecha);
        return RevisionDto.from(revisionRepository.save(revision));
    }

    public List<RevisionDto> consultarHistoricoRevisiones() {
        return revisionRepository.findAllByOrderByFechaDescIdRevisionDesc()
                .stream()
                .map(RevisionDto::from)
                .toList();
    }
}
