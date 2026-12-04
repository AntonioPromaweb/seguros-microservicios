package com.seguros.polizaservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Cliente OpenFeign hacia cliente-service.
 * El nombre del servicio se resuelve con Eureka (balanceo de carga del lado del cliente).
 */
@FeignClient(name = "cliente-service")
public interface ClienteClient {

    @GetMapping("/api/clientes/{id}")
    Map<String, Object> obtenerPorId(@PathVariable("id") Long id);
}
