package com.seguros.siniestroservice.dto;

import com.seguros.siniestroservice.model.EstadoSiniestro;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SiniestroRequest {

    @NotBlank(message = "El numero de reporte es obligatorio")
    private String numeroReporte;

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "El id de la poliza es obligatorio")
    private Long idPoliza;

    @NotNull(message = "El monto estimado es obligatorio")
    @Positive(message = "El monto estimado debe ser positivo")
    private BigDecimal montoEstimado;

    private EstadoSiniestro estado;

    public String getNumeroReporte() { return numeroReporte; }
    public void setNumeroReporte(String numeroReporte) { this.numeroReporte = numeroReporte; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Long getIdPoliza() { return idPoliza; }
    public void setIdPoliza(Long idPoliza) { this.idPoliza = idPoliza; }
    public BigDecimal getMontoEstimado() { return montoEstimado; }
    public void setMontoEstimado(BigDecimal montoEstimado) { this.montoEstimado = montoEstimado; }
    public EstadoSiniestro getEstado() { return estado; }
    public void setEstado(EstadoSiniestro estado) { this.estado = estado; }
}
