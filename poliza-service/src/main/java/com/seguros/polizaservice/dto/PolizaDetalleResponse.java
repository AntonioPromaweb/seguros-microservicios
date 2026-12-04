package com.seguros.polizaservice.dto;

import com.seguros.polizaservice.model.Poliza;
import java.util.Map;

/** Poliza junto con los datos del cliente (obtenidos del microservicio Cliente). */
public class PolizaDetalleResponse {

    private final Poliza poliza;
    private final Map<String, Object> cliente;

    public PolizaDetalleResponse(Poliza poliza, Map<String, Object> cliente) {
        this.poliza = poliza;
        this.cliente = cliente;
    }

    public Poliza getPoliza() { return poliza; }
    public Map<String, Object> getCliente() { return cliente; }
}
