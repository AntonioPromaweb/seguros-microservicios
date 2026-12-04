package com.seguros.polizaservice.repository;

import com.seguros.polizaservice.model.Poliza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolizaRepository extends JpaRepository<Poliza, Long> {
    boolean existsByNumero(String numero);
    boolean existsByNumeroAndIdNot(String numero, Long id);
    List<Poliza> findByIdCliente(Long idCliente);
}
