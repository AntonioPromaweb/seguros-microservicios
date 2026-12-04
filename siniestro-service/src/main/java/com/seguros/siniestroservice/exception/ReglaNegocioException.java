package com.seguros.siniestroservice.exception;

/** Se lanza cuando se viola una regla de negocio (duplicados, fechas incoherentes). Responde 409. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
