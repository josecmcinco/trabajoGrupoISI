package com.sigem.marcianos.service;

import com.sigem.marcianos.domain.exception.ResourceNotFoundException;
import com.sigem.marcianos.domain.model.Aeronave;
import com.sigem.marcianos.domain.model.NaveNodriza;
import com.sigem.marcianos.domain.model.Pasajero;
import com.sigem.marcianos.dto.AeronaveDto;
import com.sigem.marcianos.dto.CrearAeronaveRequest;
import com.sigem.marcianos.dto.PasajeroDto;
import com.sigem.marcianos.repository.AeronaveRepository;
import com.sigem.marcianos.repository.NaveNodrizaRepository;
import com.sigem.marcianos.repository.PasajeroRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Aeronave (OO-Method services: newAeronave, asignarPasajero,
 * bajarPasajero, consultarAeronaves, consultarPasajerosABordo).
 */
@Service
@Transactional(readOnly = true)
public class AeronaveService {

    private final AeronaveRepository aeronaveRepository;
    private final NaveNodrizaRepository naveNodrizaRepository;
    private final PasajeroRepository pasajeroRepository;

    public AeronaveService(
            AeronaveRepository aeronaveRepository,
            NaveNodrizaRepository naveNodrizaRepository,
            PasajeroRepository pasajeroRepository) {
        this.aeronaveRepository = aeronaveRepository;
        this.naveNodrizaRepository = naveNodrizaRepository;
        this.pasajeroRepository = pasajeroRepository;
    }

    @Transactional
    public AeronaveDto newAeronave(CrearAeronaveRequest request) {
        String nombre = request != null ? request.nombre() : null;
        Integer maxMarcianos = request != null ? request.maxMarcianos() : null;
        Long idOrigen = request != null ? request.idNaveOrigen() : null;
        Long idDestino = request != null ? request.idNaveDestino() : null;

        NaveNodriza origen = idOrigen != null ? naveNodrizaRepository.findById(idOrigen).orElse(null) : null;
        NaveNodriza destino = idDestino != null ? naveNodrizaRepository.findById(idDestino).orElse(null) : null;

        Aeronave aeronave = Aeronave.newAeronave(nombre, maxMarcianos, origen, destino);
        return AeronaveDto.from(aeronaveRepository.save(aeronave));
    }

    @Transactional
    public AeronaveDto asignarPasajero(Long idAeronave, Long idPasajero) {
        Aeronave aeronave = aeronaveRepository.findWithDetailsByIdAeronave(idAeronave)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una aeronave con el identificador " + idAeronave + "."));
        Pasajero pasajero = idPasajero != null
                ? pasajeroRepository.findWithAeronaveByIdPasajero(idPasajero).orElse(null)
                : null;

        aeronave.asignarPasajero(pasajero);
        pasajeroRepository.save(pasajero);
        return AeronaveDto.from(aeronaveRepository.save(aeronave));
    }

    @Transactional
    public AeronaveDto bajarPasajero(Long idAeronave, Long idPasajero) {
        Aeronave aeronave = aeronaveRepository.findWithDetailsByIdAeronave(idAeronave)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe una aeronave con el identificador " + idAeronave + "."));
        Pasajero pasajero = idPasajero != null
                ? pasajeroRepository.findWithAeronaveByIdPasajero(idPasajero).orElse(null)
                : null;

        aeronave.bajarPasajero(pasajero);
        pasajeroRepository.save(pasajero);
        return AeronaveDto.from(aeronaveRepository.save(aeronave));
    }

    public List<AeronaveDto> consultarAeronaves() {
        return aeronaveRepository.findAllByOrderByIdAeronaveAsc()
                .stream()
                .map(AeronaveDto::from)
                .toList();
    }

    public List<PasajeroDto> consultarPasajerosABordo(Long idAeronave) {
        if (!aeronaveRepository.existsById(idAeronave)) {
            throw new ResourceNotFoundException(
                    "No existe una aeronave con el identificador " + idAeronave + ".");
        }
        return pasajeroRepository.findByAeronaveActual_IdAeronaveOrderByIdPasajeroAsc(idAeronave)
                .stream()
                .map(PasajeroDto::from)
                .toList();
    }
}
