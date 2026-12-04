package com.seguros.clienteservice.services;

import com.seguros.clienteservice.dto.ClienteRequest;
import com.seguros.clienteservice.exception.RecursoNoEncontradoException;
import com.seguros.clienteservice.exception.ReglaNegocioException;
import com.seguros.clienteservice.model.Cliente;
import com.seguros.clienteservice.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> listar() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado con id " + id));
    }

    public Cliente crear(ClienteRequest req) {
        if (repository.existsByDni(req.getDni())) {
            throw new ReglaNegocioException("Ya existe un cliente con DNI " + req.getDni());
        }
        Cliente c = new Cliente();
        copiar(req, c);
        return repository.save(c);
    }

    public Cliente actualizar(Long id, ClienteRequest req) {
        Cliente c = buscarPorId(id);
        if (repository.existsByDniAndIdNot(req.getDni(), id)) {
            throw new ReglaNegocioException("Ya existe otro cliente con DNI " + req.getDni());
        }
        copiar(req, c);
        return repository.save(c);
    }

    public void eliminar(Long id) {
        repository.delete(buscarPorId(id));
    }

    private void copiar(ClienteRequest req, Cliente c) {
        c.setNombres(req.getNombres());
        c.setApellidos(req.getApellidos());
        c.setDni(req.getDni());
        c.setCorreo(req.getCorreo());
        c.setTelefono(req.getTelefono());
    }
}
