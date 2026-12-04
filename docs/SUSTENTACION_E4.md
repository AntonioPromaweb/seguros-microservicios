# Guia de sustentacion - Evaluacion 4 (OpenFeign y Resilience4j)

## 1. Que se agrego respecto a la Evaluacion 3
- **OpenFeign**: poliza-service llama a cliente-service (`ClienteClient`) y siniestro-service llama a poliza-service (`PolizaClient`). Se usa el nombre del servicio en Eureka, no una URL fija.
- **Resilience4j**: cada llamada va dentro de un Circuit Breaker (`clienteService`, `polizaService`) con Time Limiter de 3 s y Fallback.
- **Despliegue**: Railway (MySQL, Eureka, Config Server, cliente y poliza). Plan gratuito = max. 5 servicios.

## 2. Preguntas probables y respuestas cortas
**¿Que es OpenFeign?** Cliente HTTP declarativo: se escribe una interfaz con `@FeignClient` y anotaciones de Spring MVC, y Spring genera la implementacion. Con Eureka, resuelve el nombre del servicio y balancea la carga.

**¿Por que Feign y no RestClient?** Menos codigo repetitivo, la llamada se lee como una llamada a metodo y se integra con Eureka y con Circuit Breaker.

**¿Que es un Circuit Breaker?** Un interruptor que corta las llamadas a un servicio que falla para no saturarlo ni hacer esperar al usuario. Estados: CLOSED (normal), OPEN (corta y responde fallback), HALF-OPEN (prueba algunas llamadas y decide si cierra).

**¿Que configuraste?** Ventana de 6 llamadas, minimo 3, abre con 50 % de fallos, 15 s abierto, 2 llamadas de prueba en half-open, timeout de 3 s por llamada.

**¿Que es el Fallback?** La respuesta alternativa cuando el servicio no responde o el circuito esta abierto. En consultas (detalle) devuelve datos parciales con `"fallback": true` (200). Al crear/actualizar una poliza devuelve 503, para no guardar sin validar al cliente.

**¿Por que el 404 no cuenta como fallo?** Es una respuesta de negocio valida (el cliente no existe), no una caida del servicio.

**¿Que demostraste?** Normal (4.1, 4.2) -> apagar cliente-service: fallback 200 (4.3) y 503 al crear (4.5) -> circuito abierto, respuesta en ~10 ms -> reiniciar y recuperacion (4.6).

**¿Por que el Gateway devolvio 500 cuando poliza estaba apagado?** Porque el Gateway no encontro ninguna instancia en Eureka; el 503 del Circuit Breaker solo ocurre cuando poliza-service esta vivo y el dependiente (cliente) esta caido.

**¿Por que no desplegaste todo?** El plan gratuito de Railway limita los servicios por proyecto (5). Siniestro y Gateway se demostraron en local; el procedimiento completo esta en `docs/DESPLIEGUE.md`.

## 3. Demostracion en vivo (orden sugerido)
1. `.\iniciar-todo.ps1` y mostrar Eureka (localhost:8761).
2. Postman: 4.1 y 4.2 (Feign normal).
3. Cerrar la ventana de cliente-service -> 4.3 (fallback), repetir 3 veces -> 4.5 (503).
4. Reiniciar cliente-service, esperar ~30 s -> 4.6 (vuelve lo normal).
