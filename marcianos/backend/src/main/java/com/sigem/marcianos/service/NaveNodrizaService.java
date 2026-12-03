package com.sigem.marcianos.service;

import com.sigem.marcianos.domain.model.NaveNodriza;
import com.sigem.marcianos.dto.CrearNaveNodrizaRequest;
import com.sigem.marcianos.dto.NaveNodrizaDto;
import com.sigem.marcianos.repository.NaveNodrizaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for NaveNodriza (OO-Method services: newNaveNodriza, consultarNavesNodriza).
 */
@Service
@Transactional(readOnly = true)
public class NaveNodrizaService {

    private final NaveNodrizaRepository naveNodrizaRepository;

    public NaveNodrizaService(NaveNodrizaRepository naveNodrizaRepository) {
        this.naveNodrizaRepository = naveNodrizaRepository;
    }

    @Transactional
    public NaveNodrizaDto newNaveNodriza(CrearNaveNodrizaRequest request) {
        String nombre = request != null ? request.nombre() : null;
        NaveNodriza nave = NaveNodriza.newNaveNodriza(nombre);
        return NaveNodrizaDto.from(naveNodrizaRepository.save(nave));
    }

    public List<NaveNodrizaDto> consultarNavesNodriza() {
        return naveNodrizaRepository.findAllByOrderByIdNaveNodrizaAsc()
                .stream()
                .map(NaveNodrizaDto::from)
                .toList();
    }
}
