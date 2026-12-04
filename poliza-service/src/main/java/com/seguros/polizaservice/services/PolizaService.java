package com.seguros.polizaservice.services;

import com.seguros.polizaservice.dto.PolizaDetalleResponse;
import com.seguros.polizaservice.dto.PolizaRequest;
import com.seguros.polizaservice.exception.RecursoNoEncontradoException;
import com.seguros.polizaservice.exception.ReglaNegocioException;
import com.seguros.polizaservice.model.EstadoPoliza;
import com.seguros.polizaservice.model.Poliza;
import com.seguros.polizaservice.repository.PolizaRepository;
import com.seguros.polizaservice.exception.ServicioNoDisponibleException;
import feign.FeignException;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import com.seguros.polizaservice.client.ClienteClient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.Map;

@Service
public class PolizaService {

    private final PolizaRepository repository;
    private final ClienteClient clienteClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public PolizaService(PolizaRepository repository, ClienteClient clienteClient,
                         CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.repository = repository;
        this.clienteClient = clienteClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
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
        return new PolizaDetalleResponse(p, consultarCliente(p.getIdCliente(), this::clienteFallback));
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

    /**
     * Valida/obtiene un cliente (usado al crear, actualizar y listar por cliente).
     * Si cliente-service no responde, el fallback lanza 503 para no crear datos sin validar.
     */
    public Map<String, Object> obtenerCliente(Long idCliente) {
        return consultarCliente(idCliente, ex -> {
            throw new ServicioNoDisponibleException(
                    "Servicio de clientes no disponible (Circuit Breaker). Intente nuevamente en unos segundos");
        });
    }

    /**
     * Llamada OpenFeign a cliente-service protegida con Resilience4j Circuit Breaker.
     * Un 404 es una respuesta de negocio valida: no cuenta como fallo del circuito.
     */
    private Map<String, Object> consultarCliente(Long idCliente, Function<Throwable, Map<String, Object>> fallback) {
        Optional<Map<String, Object>> resultado = circuitBreakerFactory.create("clienteService").run(
                () -> {
                    try {
                        return Optional.of(clienteClient.obtenerPorId(idCliente));
                    } catch (FeignException.NotFound e) {
                        return Optional.<Map<String, Object>>empty();
                    }
                },
                ex -> Optional.of(fallback.apply(ex)));
        return resultado.orElseThrow(
                () -> new RecursoNoEncontradoException("Cliente no encontrado con id " + idCliente));
    }

    /** Respuesta degradada cuando cliente-service no esta disponible (Fallback). */
    private Map<String, Object> clienteFallback(Throwable ex) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("fallback", true);
        m.put("mensaje", "Servicio de clientes no disponible. Se muestran datos parciales");
        return m;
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
