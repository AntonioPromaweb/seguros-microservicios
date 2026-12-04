package com.seguros.siniestroservice.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "siniestros")
public class Siniestro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String numeroReporte;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fecha;

    // Referencia por ID al microservicio Poliza
    @Column(nullable = false)
    private Long idPoliza;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montoEstimado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSiniestro estado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
