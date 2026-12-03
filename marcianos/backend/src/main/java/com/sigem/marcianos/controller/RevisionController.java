package com.sigem.marcianos.controller;

import com.sigem.marcianos.dto.CrearRevisionRequest;
import com.sigem.marcianos.dto.RevisionDto;
import com.sigem.marcianos.service.RevisionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/revisiones")
public class RevisionController {

    private final RevisionService revisionService;

    public RevisionController(RevisionService revisionService) {
        this.revisionService = revisionService;
    }

    @GetMapping
    public List<RevisionDto> consultarHistoricoRevisiones() {
        return revisionService.consultarHistoricoRevisiones();
    }

    @PostMapping
    public ResponseEntity<RevisionDto> newRevision(@RequestBody CrearRevisionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(revisionService.newRevision(request));
    }
}
