package com.seguros.polizaservice.controller;

import com.seguros.polizaservice.dto.PolizaDetalleResponse;
import com.seguros.polizaservice.dto.PolizaRequest;
import com.seguros.polizaservice.model.Poliza;
import com.seguros.polizaservice.services.PolizaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polizas")
public class PolizaController {

    private final PolizaService service;

    public PolizaController(PolizaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Poliza> listar(@RequestParam(required = false) Long idCliente) {
        return idCliente != null ? service.listarPorCliente(idCliente) : service.listar();
    }

    @GetMapping("/{id}")
    public Poliza buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/{id}/detalle")
    public PolizaDetalleResponse detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PostMapping
    public ResponseEntity<Poliza> crear(@Valid @RequestBody PolizaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    public Poliza actualizar(@PathVariable Long id, @Valid @RequestBody PolizaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
