package com.sigem.marcianos.controller;

import com.sigem.marcianos.dto.AeronaveDto;
import com.sigem.marcianos.dto.CrearAeronaveRequest;
import com.sigem.marcianos.dto.MovimientoPasajeroRequest;
import com.sigem.marcianos.dto.PasajeroDto;
import com.sigem.marcianos.service.AeronaveService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aeronaves")
public class AeronaveController {

    private final AeronaveService aeronaveService;

    public AeronaveController(AeronaveService aeronaveService) {
        this.aeronaveService = aeronaveService;
    }

    @GetMapping
    public List<AeronaveDto> consultarAeronaves() {
        return aeronaveService.consultarAeronaves();
    }

    @GetMapping("/{idAeronave}/pasajeros")
    public List<PasajeroDto> consultarPasajerosABordo(@PathVariable Long idAeronave) {
        return aeronaveService.consultarPasajerosABordo(idAeronave);
    }

    @PostMapping
    public ResponseEntity<AeronaveDto> newAeronave(@RequestBody CrearAeronaveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aeronaveService.newAeronave(request));
    }

    @PostMapping("/{idAeronave}/asignar-pasajero")
    public AeronaveDto asignarPasajero(
            @PathVariable Long idAeronave,
            @RequestBody MovimientoPasajeroRequest request) {
        Long idPasajero = request != null ? request.idPasajero() : null;
        return aeronaveService.asignarPasajero(idAeronave, idPasajero);
    }

    @PostMapping("/{idAeronave}/bajar-pasajero")
    public AeronaveDto bajarPasajero(
            @PathVariable Long idAeronave,
            @RequestBody MovimientoPasajeroRequest request) {
        Long idPasajero = request != null ? request.idPasajero() : null;
        return aeronaveService.bajarPasajero(idAeronave, idPasajero);
    }
}
