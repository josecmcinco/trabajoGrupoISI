package com.sigem.marcianos.controller;

import com.sigem.marcianos.dto.CrearPasajeroRequest;
import com.sigem.marcianos.dto.EmbarquePasajeroRequest;
import com.sigem.marcianos.dto.PasajeroDto;
import com.sigem.marcianos.service.PasajeroService;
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
@RequestMapping("/api/pasajeros")
public class PasajeroController {

    private final PasajeroService pasajeroService;

    public PasajeroController(PasajeroService pasajeroService) {
        this.pasajeroService = pasajeroService;
    }

    @GetMapping
    public List<PasajeroDto> consultarPasajeros() {
        return pasajeroService.consultarPasajeros();
    }

    @PostMapping
    public ResponseEntity<PasajeroDto> newPasajero(@RequestBody CrearPasajeroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pasajeroService.newPasajero(request));
    }

    @PostMapping("/{idPasajero}/subir-aeronave")
    public PasajeroDto subirAeronave(
            @PathVariable Long idPasajero,
            @RequestBody EmbarquePasajeroRequest request) {
        Long idAeronave = request != null ? request.idAeronave() : null;
        return pasajeroService.subirAeronave(idPasajero, idAeronave);
    }

    @PostMapping("/{idPasajero}/bajar-aeronave")
    public PasajeroDto bajarAeronave(
            @PathVariable Long idPasajero,
            @RequestBody EmbarquePasajeroRequest request) {
        Long idAeronave = request != null ? request.idAeronave() : null;
        return pasajeroService.bajarAeronave(idPasajero, idAeronave);
    }
}
