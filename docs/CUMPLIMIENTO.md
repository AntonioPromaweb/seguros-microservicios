# Cumplimiento de requisitos - Laboratorio 24

| Requisito | Dónde se cumple |
|---|---|
| CRUD de Cliente (nombres, apellidos, DNI, correo, teléfono) | `cliente-service`, `/api/clientes` |
| Póliza (número, tipo, fechas, monto, cliente, estado VIGENTE/VENCIDA/CANCELADA) | `poliza-service`, `/api/polizas` |
| Siniestro (reporte, descripción, fecha, póliza, monto, estado REGISTRADO/EN_EVALUACION/APROBADO/RECHAZADO) | `siniestro-service`, `/api/siniestros` |
| Validaciones de datos | DTO con Bean Validation en cada servicio |
| Consultas entre servicios | `GET /api/polizas/{id}/detalle` y `GET /api/siniestros/{id}/detalle` |
| Una base de datos y un puerto por servicio | `bd_cliente`/8081, `bd_poliza`/8082, `bd_siniestro`/8083 |
| DTO y manejo de errores (400, 404, 409, 503) | `GlobalExceptionHandler` en cada servicio |
| `application.yml` con perfiles dev/prod (y test) | `config-server/src/main/resources/config-repo/` |
| Eureka Server | `eureka-server` (8761) |
| Config Server (YAML distribuido) | `config-server` (8888) |
| API Gateway | `api-gateway` (8080) |
| Referencias por ID entre servicios | `idCliente` en póliza, `idPoliza` en siniestro |
| Postman (éxito y error) | `postman/Seguros_Microservicios.postman_collection.json` |
| README de ejecución | `README.md` |
| Script SQL | `scripts/` |
| Diagrama de microservicios y bases de datos | `docs/diagrama_microservicios.png` |
| 5 conclusiones y dificultad con solución | `docs/CONCLUSIONES.md` |
| Preparación de sustentación | `docs/SUSTENTACION.md` |
