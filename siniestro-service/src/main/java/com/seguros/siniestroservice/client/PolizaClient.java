package com.seguros.siniestroservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Cliente OpenFeign hacia poliza-service.
 * El nombre del servicio se resuelve con Eureka (balanceo de carga del lado del cliente).
 */
@FeignClient(name = "poliza-service")
public interface PolizaClient {

    @GetMapping("/api/polizas/{id}/detalle")
    Map<String, Object> obtenerDetalle(@PathVariable("id") Long id);
}
