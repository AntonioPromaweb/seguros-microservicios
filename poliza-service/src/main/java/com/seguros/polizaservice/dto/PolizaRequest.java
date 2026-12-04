package com.seguros.polizaservice.dto;

import com.seguros.polizaservice.model.EstadoPoliza;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PolizaRequest {

    @NotBlank(message = "El numero de poliza es obligatorio")
    private String numero;

    @NotBlank(message = "El tipo de seguro es obligatorio")
    private String tipoSeguro;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    private LocalDate fechaVencimiento;

    @NotNull(message = "El monto asegurado es obligatorio")
    @Positive(message = "El monto asegurado debe ser positivo")
    private BigDecimal montoAsegurado;

    @NotNull(message = "El id del cliente es obligatorio")
    private Long idCliente;

    private EstadoPoliza estado;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getTipoSeguro() { return tipoSeguro; }
    public void setTipoSeguro(String tipoSeguro) { this.tipoSeguro = tipoSeguro; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public BigDecimal getMontoAsegurado() { return montoAsegurado; }
    public void setMontoAsegurado(BigDecimal montoAsegurado) { this.montoAsegurado = montoAsegurado; }
    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public EstadoPoliza getEstado() { return estado; }
    public void setEstado(EstadoPoliza estado) { this.estado = estado; }
}
