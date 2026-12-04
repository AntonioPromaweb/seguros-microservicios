package com.seguros.siniestroservice.controller;

import com.seguros.siniestroservice.dto.EstadoRequest;
import com.seguros.siniestroservice.dto.SiniestroDetalleResponse;
import com.seguros.siniestroservice.dto.SiniestroRequest;
import com.seguros.siniestroservice.model.Siniestro;
import com.seguros.siniestroservice.services.SiniestroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/siniestros")
public class SiniestroController {

    private final SiniestroService service;

    public SiniestroController(SiniestroService service) {
        this.service = service;
    }

    @GetMapping
    public List<Siniestro> listar(@RequestParam(required = false) Long idPoliza) {
        return idPoliza != null ? service.listarPorPoliza(idPoliza) : service.listar();
    }

    @GetMapping("/{id}")
    public Siniestro buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/{id}/detalle")
    public SiniestroDetalleResponse detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PostMapping
    public ResponseEntity<Siniestro> crear(@Valid @RequestBody SiniestroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public Siniestro actualizar(@PathVariable Long id, @Valid @RequestBody SiniestroRequest req) {
        return service.actualizar(id, req);
    }

    @PatchMapping("/{id}/estado")
    public Siniestro cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return service.cambiarEstado(id, req.getEstado());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
