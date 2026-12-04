package com.seguros.siniestroservice.services;

import com.seguros.siniestroservice.dto.SiniestroDetalleResponse;
import com.seguros.siniestroservice.dto.SiniestroRequest;
import com.seguros.siniestroservice.exception.RecursoNoEncontradoException;
import com.seguros.siniestroservice.exception.ReglaNegocioException;
import com.seguros.siniestroservice.model.EstadoSiniestro;
import com.seguros.siniestroservice.model.Siniestro;
import com.seguros.siniestroservice.repository.SiniestroRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class SiniestroService {

    private final SiniestroRepository repository;
    private final RestClient polizaClient;

    public SiniestroService(SiniestroRepository repository, RestClient polizaRestClient) {
        this.repository = repository;
        this.polizaClient = polizaRestClient;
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

    /** Comunicacion HTTP con el microservicio Poliza (que a su vez consulta a Cliente). */
    public Map<String, Object> obtenerDetallePoliza(Long idPoliza) {
        try {
            return polizaClient.get()
                    .uri("/api/polizas/{id}/detalle", idPoliza)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("Poliza no encontrada con id " + idPoliza);
        }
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
