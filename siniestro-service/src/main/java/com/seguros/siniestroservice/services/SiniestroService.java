package com.seguros.siniestroservice.services;

import com.seguros.siniestroservice.dto.SiniestroDetalleResponse;
import com.seguros.siniestroservice.dto.SiniestroRequest;
import com.seguros.siniestroservice.exception.RecursoNoEncontradoException;
import com.seguros.siniestroservice.exception.ReglaNegocioException;
import com.seguros.siniestroservice.model.EstadoSiniestro;
import com.seguros.siniestroservice.model.Siniestro;
import com.seguros.siniestroservice.repository.SiniestroRepository;
import feign.FeignException;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import com.seguros.siniestroservice.client.PolizaClient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
public class SiniestroService {

    private final SiniestroRepository repository;
    private final PolizaClient polizaClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public SiniestroService(SiniestroRepository repository, PolizaClient polizaClient,
                           CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.repository = repository;
        this.polizaClient = polizaClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public List<Siniestro> listar() {
        return repository.findAll();
    }

    public List<Siniestro> listarPorPoliza(Long idPoliza) {
        return repository.findByIdPoliza(idPoliza);
    }

    public Siniestro buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Siniestro no encontrado con id " + id));
    }

    /** Siniestro + poliza + cliente (consulta encadenada Siniestro -> Poliza -> Cliente). */
    public SiniestroDetalleResponse detalle(Long id) {
        Siniestro s = buscarPorId(id);
        return new SiniestroDetalleResponse(s, obtenerDetallePoliza(s.getIdPoliza()));
    }

    public Siniestro crear(SiniestroRequest req) {
        if (repository.existsByNumeroReporte(req.getNumeroReporte())) {
            throw new ReglaNegocioException("Ya existe un siniestro con numero de reporte " + req.getNumeroReporte());
        }
        obtenerDetallePoliza(req.getIdPoliza()); // 404 si la poliza no existe
        Siniestro s = new Siniestro();
        copiar(req, s);
        return repository.save(s);
    }

    public Siniestro actualizar(Long id, SiniestroRequest req) {
        Siniestro s = buscarPorId(id);
        if (repository.existsByNumeroReporteAndIdNot(req.getNumeroReporte(), id)) {
            throw new ReglaNegocioException("Ya existe otro siniestro con numero de reporte " + req.getNumeroReporte());
        }
        obtenerDetallePoliza(req.getIdPoliza());
        copiar(req, s);
        return repository.save(s);
    }

    public Siniestro cambiarEstado(Long id, EstadoSiniestro estado) {
        Siniestro s = buscarPorId(id);
        s.setEstado(estado);
        return repository.save(s);
    }

    public void eliminar(Long id) {
        repository.delete(buscarPorId(id));
    }

    /**
     * Llamada OpenFeign a poliza-service protegida con Resilience4j Circuit Breaker.
     * Un 404 es una respuesta de negocio valida: no cuenta como fallo del circuito.
     */
    public Map<String, Object> obtenerDetallePoliza(Long idPoliza) {
        Optional<Map<String, Object>> resultado = circuitBreakerFactory.create("polizaService").run(
                () -> {
                    try {
                        return Optional.of(polizaClient.obtenerDetalle(idPoliza));
                    } catch (FeignException.NotFound e) {
                        return Optional.<Map<String, Object>>empty();
                    }
                },
                ex -> Optional.of(polizaFallback(idPoliza)));
        return resultado.orElseThrow(
                () -> new RecursoNoEncontradoException("Poliza no encontrada con id " + idPoliza));
    }

    /** Respuesta degradada cuando poliza-service no esta disponible (Fallback). */
    private Map<String, Object> polizaFallback(Long idPoliza) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("fallback", true);
        m.put("idPoliza", idPoliza);
        m.put("mensaje", "Servicio de polizas no disponible. Se muestran datos parciales");
        return m;
    }

    private void copiar(SiniestroRequest req, Siniestro s) {
        s.setNumeroReporte(req.getNumeroReporte());
        s.setDescripcion(req.getDescripcion());
        s.setFecha(req.getFecha());
        s.setIdPoliza(req.getIdPoliza());
        s.setMontoEstimado(req.getMontoEstimado());
        s.setEstado(req.getEstado() != null ? req.getEstado() : EstadoSiniestro.REGISTRADO);
    }
}
