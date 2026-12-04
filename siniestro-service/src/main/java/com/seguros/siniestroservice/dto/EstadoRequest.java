package com.seguros.siniestroservice.dto;

import com.seguros.siniestroservice.model.EstadoSiniestro;
import jakarta.validation.constraints.NotNull;

public class EstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoSiniestro estado;

    public EstadoSiniestro getEstado() { return estado; }
    public void setEstado(EstadoSiniestro estado) { this.estado = estado; }
}
