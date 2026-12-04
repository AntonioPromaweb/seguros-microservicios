package com.seguros.siniestroservice.exception;

/** El microservicio dependiente no responde (circuito abierto o fallo de comunicacion). */
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String message) { super(message); }
}
