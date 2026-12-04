package com.seguros.siniestroservice.repository;

import com.seguros.siniestroservice.model.Siniestro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiniestroRepository extends JpaRepository<Siniestro, Long> {
    boolean existsByNumeroReporte(String numeroReporte);
    boolean existsByNumeroReporteAndIdNot(String numeroReporte, Long id);
    List<Siniestro> findByIdPoliza(Long idPoliza);
}
