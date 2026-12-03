package com.sigem.marcianos.controller;

import com.sigem.marcianos.dto.CrearNaveNodrizaRequest;
import com.sigem.marcianos.dto.NaveNodrizaDto;
import com.sigem.marcianos.service.NaveNodrizaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/naves-nodriza")
public class NaveNodrizaController {

    private final NaveNodrizaService naveNodrizaService;

    public NaveNodrizaController(NaveNodrizaService naveNodrizaService) {
        this.naveNodrizaService = naveNodrizaService;
    }

    @GetMapping
    public List<NaveNodrizaDto> consultarNavesNodriza() {
        return naveNodrizaService.consultarNavesNodriza();
    }

    @PostMapping
    public ResponseEntity<NaveNodrizaDto> newNaveNodriza(@RequestBody CrearNaveNodrizaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(naveNodrizaService.newNaveNodriza(request));
    }
}
