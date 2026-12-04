package com.seguros.polizaservice.services;

import com.seguros.polizaservice.dto.PolizaDetalleResponse;
import com.seguros.polizaservice.dto.PolizaRequest;
import com.seguros.polizaservice.exception.RecursoNoEncontradoException;
import com.seguros.polizaservice.exception.ReglaNegocioException;
import com.seguros.polizaservice.model.EstadoPoliza;
import com.seguros.polizaservice.model.Poliza;
import com.seguros.polizaservice.repository.PolizaRepository;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class PolizaService {

    private final PolizaRepository repository;
    private final RestClient clienteClient;

    public PolizaService(PolizaRepository repository, RestClient clienteRestClient) {
        this.repository = repository;
        this.clienteClient = clienteRestClient;
    }

    public List<Poliza> listar() {
        return repository.findAll();
    }

    public List<Poliza> listarPorCliente(Long idCliente) {
        obtenerCliente(idCliente); // 404 si el cliente no existe
        return repository.findByIdCliente(idCliente);
    }

    public Poliza buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Poliza no encontrada con id " + id));
    }

    public PolizaDetalleResponse detalle(Long id) {
        Poliza p = buscarPorId(id);
        return new PolizaDetalleResponse(p, obtenerCliente(p.getIdCliente()));
    }

    public Poliza crear(PolizaRequest req) {
        validarFechas(req);
        if (repository.existsByNumero(req.getNumero())) {
            throw new ReglaNegocioException("Ya existe una poliza con numero " + req.getNumero());
        }
        obtenerCliente(req.getIdCliente()); // 404 si el cliente no existe
        Poliza p = new Poliza();
        copiar(req, p);
        return repository.save(p);
    }

    public Poliza actualizar(Long id, PolizaRequest req) {
        validarFechas(req);
        Poliza p = buscarPorId(id);
        if (repository.existsByNumeroAndIdNot(req.getNumero(), id)) {
            throw new ReglaNegocioException("Ya existe otra poliza con numero " + req.getNumero());
        }
        obtenerCliente(req.getIdCliente());
        copiar(req, p);
        return repository.save(p);
    }

    public void eliminar(Long id) {
        repository.delete(buscarPorId(id));
    }

    /** Comunicacion HTTP con el microservicio Cliente (por nombre, resuelto con Eureka). */
    public Map<String, Object> obtenerCliente(Long idCliente) {
        try {
            return clienteClient.get()
                    .uri("/api/clientes/{id}", idCliente)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("Cliente no encontrado con id " + idCliente);
        }
    }

    private void validarFechas(PolizaRequest req) {
        if (!req.getFechaVencimiento().isAfter(req.getFechaInicio())) {
            throw new ReglaNegocioException("La fecha de vencimiento debe ser posterior a la de inicio");
        }
    }

    private void copiar(PolizaRequest req, Poliza p) {
        p.setNumero(req.getNumero());
        p.setTipoSeguro(req.getTipoSeguro());
        p.setFechaInicio(req.getFechaInicio());
        p.setFechaVencimiento(req.getFechaVencimiento());
        p.setMontoAsegurado(req.getMontoAsegurado());
        p.setIdCliente(req.getIdCliente());
        p.setEstado(req.getEstado() != null ? req.getEstado() : EstadoPoliza.VIGENTE);
    }
}
