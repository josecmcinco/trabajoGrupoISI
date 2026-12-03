package com.sigem.marcianos.service;

import com.sigem.marcianos.domain.exception.ResourceNotFoundException;
import com.sigem.marcianos.domain.model.Aeronave;
import com.sigem.marcianos.domain.model.Pasajero;
import com.sigem.marcianos.dto.CrearPasajeroRequest;
import com.sigem.marcianos.dto.PasajeroDto;
import com.sigem.marcianos.repository.AeronaveRepository;
import com.sigem.marcianos.repository.PasajeroRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Pasajero (OO-Method services: newPasajero, subirAeronave,
 * bajarAeronave, consultarPasajeros).
 */
@Service
@Transactional(readOnly = true)
public class PasajeroService {

    private final PasajeroRepository pasajeroRepository;
    private final AeronaveRepository aeronaveRepository;

    public PasajeroService(PasajeroRepository pasajeroRepository, AeronaveRepository aeronaveRepository) {
        this.pasajeroRepository = pasajeroRepository;
        this.aeronaveRepository = aeronaveRepository;
    }

    @Transactional
    public PasajeroDto newPasajero(CrearPasajeroRequest request) {
        String nombre = request != null ? request.nombre() : null;
        Pasajero pasajero = Pasajero.newPasajero(nombre);
        return PasajeroDto.from(pasajeroRepository.save(pasajero));
    }

    @Transactional
    public PasajeroDto subirAeronave(Long idPasajero, Long idAeronave) {
        Pasajero pasajero = pasajeroRepository.findWithAeronaveByIdPasajero(idPasajero)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un pasajero con el identificador " + idPasajero + "."));
        Aeronave aeronave = idAeronave != null
                ? aeronaveRepository.findWithDetailsByIdAeronave(idAeronave).orElse(null)
                : null;

        pasajero.subirAeronave(aeronave);
        aeronaveRepository.save(aeronave);
        return PasajeroDto.from(pasajeroRepository.save(pasajero));
    }

    @Transactional
    public PasajeroDto bajarAeronave(Long idPasajero, Long idAeronave) {
        Pasajero pasajero = pasajeroRepository.findWithAeronaveByIdPasajero(idPasajero)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un pasajero con el identificador " + idPasajero + "."));
        Aeronave aeronave = idAeronave != null
                ? aeronaveRepository.findWithDetailsByIdAeronave(idAeronave).orElse(null)
                : null;

        pasajero.bajarAeronave(aeronave);
        aeronaveRepository.save(aeronave);
        return PasajeroDto.from(pasajeroRepository.save(pasajero));
    }

    public List<PasajeroDto> consultarPasajeros() {
        return pasajeroRepository.findAllByOrderByIdPasajeroAsc()
                .stream()
                .map(PasajeroDto::from)
                .toList();
    }
}
