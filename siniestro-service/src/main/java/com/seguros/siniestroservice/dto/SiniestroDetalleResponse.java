package com.seguros.siniestroservice.dto;

import com.seguros.siniestroservice.model.Siniestro;
import java.util.Map;

/** Siniestro junto con su poliza y el cliente de esa poliza (consulta encadenada). */
public class SiniestroDetalleResponse {

    private final Siniestro siniestro;
    private final Map<String, Object> polizaYCliente;

    public SiniestroDetalleResponse(Siniestro siniestro, Map<String, Object> polizaYCliente) {
        this.siniestro = siniestro;
        this.polizaYCliente = polizaYCliente;
    }

    public Siniestro getSiniestro() { return siniestro; }
    public Map<String, Object> getPolizaYCliente() { return polizaYCliente; }
}
