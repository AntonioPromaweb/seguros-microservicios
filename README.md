# Laboratorio 24 - Sistema de gestión de seguros (Microservicios)

**Estudiante:** Vasquez Flores, Luis Antonio  
**Curso:** Desarrollo de Aplicaciones Web - Arquitectura de Microservicios con Spring Boot, Eureka Server, API Gateway y Configuración Distribuida mediante YAML

Spring Boot 4.2.0 · Spring Cloud 2026.0.0 · Java 17 · Maven · Spring Data JPA · MySQL/MariaDB

## Componentes

| Componente | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| eureka-server | 8761 | - | Registro y descubrimiento de servicios |
| config-server | 8888 | - | Configuración distribuida: sirve los YAML por servicio y perfil |
| api-gateway | 8080 | - | Entrada única; enruta a los servicios por nombre (`lb://`) |
| cliente-service | 8081 | bd_cliente | CRUD de asegurados |
| poliza-service | 8082 | bd_poliza | CRUD de pólizas; valida que el cliente exista (llama a cliente-service) |
| siniestro-service | 8083 | bd_siniestro | CRUD de siniestros; valida que la póliza exista (llama a poliza-service) |

Cada servicio de negocio tiene su propia base de datos; las referencias se hacen por ID (`idCliente`, `idPoliza`), sin compartir tablas.
Las llamadas entre servicios usan el **nombre registrado en Eureka** (`http://cliente-service`, `http://poliza-service`), no URLs fijas.

## Requisitos
- JDK 17 o superior y Maven 3.9.x
- MariaDB/MySQL (XAMPP) en el puerto **3307**, usuario `root` sin contraseña (dev/test)
- SQLyog y Postman

## Preparar las bases de datos
En SQLyog (localhost:3307) ejecutar `scripts/01_crear_bases.sql`. Las tablas las crea Hibernate.

## Ejecución (orden obligatorio)
Cada comando en su propia terminal, dentro de su carpeta, esperando a que el anterior termine de arrancar:

```
1. cd eureka-server     && mvn spring-boot:run     (http://localhost:8761)
2. cd config-server     && mvn spring-boot:run     (http://localhost:8888)
3. cd cliente-service   && mvn spring-boot:run
4. cd poliza-service    && mvn spring-boot:run
5. cd siniestro-service && mvn spring-boot:run
6. cd api-gateway       && mvn spring-boot:run
```

Atajo en PowerShell: `.\iniciar-todo.ps1` (o `.\iniciar-todo.ps1 -Perfil test`).  
Si PowerShell lo bloquea: `Set-ExecutionPolicy -Scope Process Bypass`.

Verificación: en `http://localhost:8761` deben aparecer API-GATEWAY, CLIENTE-SERVICE, POLIZA-SERVICE y SINIESTRO-SERVICE.
Para compilar sin ejecutar pruebas: `mvn clean package -DskipTests` en cada carpeta.

## Configuración distribuida y perfiles (dev / test / prod)
Cada servicio solo trae un `application.yml` mínimo (nombre, perfil activo e import del Config Server). Todo lo demás vive en
`config-server/src/main/resources/config-repo/`:

| Archivo | Contenido |
|---|---|
| `application.yml` | Compartido: URL de Eureka y actuator |
| `<servicio>.yml` | Puerto del servicio |
| `<servicio>-dev.yml` | Perfil dev |
| `<servicio>-test.yml` | Perfil test |
| `<servicio>-prod.yml` | Perfil prod |
| `api-gateway.yml` | Puerto 8080 y rutas del gateway |

El perfil se elige con la variable `SPRING_PROFILES_ACTIVE` (por defecto `dev`).

| Valor | dev | test | prod |
|---|---|---|---|
| Base de datos | `bd_*` en localhost:3307 | `bd_*_test` en localhost:3307 | `${DB_HOST}:${DB_PORT}` |
| Usuario / clave | `root` / vacía | `root` / vacía | `${DB_USER}` / `${DB_PASSWORD}` |
| `ddl-auto` | `update` | `create-drop` (se recrea cada vez) | `validate` |
| `show-sql` | true | false | false |
| SSL de la conexión | false | false | true |
| Logs `com.seguros` | DEBUG | INFO | INFO (root WARN) |

Ejemplo test (PowerShell): `$env:SPRING_PROFILES_ACTIVE="test"; mvn spring-boot:run`.  
Prod: definir `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT` en la terminal del Config Server y de cada servicio, y ejecutar antes `scripts/02_tablas_prod.sql`.

## Endpoints (todos por el API Gateway, puerto 8080)

- **Clientes** `/api/clientes`: GET lista · GET `/{id}` · POST · PUT `/{id}` · DELETE `/{id}`
- **Pólizas** `/api/polizas`: GET lista (opcional `?idCliente=1`) · GET `/{id}` · GET `/{id}/detalle` (póliza + cliente) · POST · PUT `/{id}` · DELETE `/{id}`
- **Siniestros** `/api/siniestros`: GET lista (opcional `?idPoliza=1`) · GET `/{id}` · GET `/{id}/detalle` (siniestro + póliza + cliente) · POST · PUT `/{id}` · PATCH `/{id}/estado` · DELETE `/{id}`

Estados de póliza: `VIGENTE`, `VENCIDA`, `CANCELADA`. Estados de siniestro: `REGISTRADO`, `EN_EVALUACION`, `APROBADO`, `RECHAZADO`.

## Validaciones y errores

| Situación | Código |
|---|---|
| Campos vacíos, DNI/correo/teléfono inválidos, montos no positivos, JSON o enum inválido | 400 |
| Cliente / póliza / siniestro inexistente (también al referenciarlo por ID) | 404 |
| DNI, número de póliza o de reporte duplicado; vencimiento no posterior al inicio | 409 |
| Servicio dependiente no registrado en Eureka o caído | 503 |

## Pruebas en Postman
Importar `postman/Seguros_Microservicios.postman_collection.json` (variable `base` = `http://localhost:8080`). Ejecutar en orden: Cliente → Póliza → Siniestro.

## Estructura de paquetes (servicios de negocio)
`model`, `dto`, `repository`, `services`, `controller`, `exception` y `config` (RestClient con balanceo de carga por Eureka).

## Diagrama de arquitectura

![Arquitectura de microservicios](docs/diagrama_microservicios.png)

## Documentación adicional

- [Conclusiones](docs/CONCLUSIONES.md)
- [Guía de sustentación](docs/SUSTENTACION.md)
- [Cumplimiento de requisitos](docs/CUMPLIMIENTO.md)

---

## Evaluación 4: OpenFeign y Resilience4j

Comunicación entre microservicios con **Spring Cloud OpenFeign** (nombre del servicio resuelto por Eureka) protegida con **Resilience4j** (Circuit Breaker + Time Limiter + Fallback).

| Llamada | Cliente Feign | Circuit Breaker | Fallback |
|---|---|---|---|
| poliza-service → cliente-service | `ClienteClient` | `clienteService` | Detalle: respuesta parcial `fallback=true` (200). Crear/actualizar: 503 |
| siniestro-service → poliza-service | `PolizaClient` | `polizaService` | Respuesta parcial `fallback=true` (200) |

Configuración del circuito (`ResilienceConfig`): ventana de 6 llamadas, mínimo 3, abre con 50 % de fallos, 15 s en estado abierto, 2 llamadas en half-open, timeout de 3 s. Un 404 es respuesta de negocio y no cuenta como fallo.

### Pruebas (Postman, carpeta "4. OpenFeign y Resilience4j")
1. 4.1 / 4.2: Feign normal (póliza + cliente; siniestro + póliza + cliente).
2. Detener `cliente-service` → 4.3 (fallback 200), 4.5 (503 al crear póliza).
3. Detener `poliza-service` → 4.4 (fallback en siniestro).
4. Reiniciar el servicio, esperar ~30 s → 4.6 (circuito cerrado, respuesta normal).

### Instalación y ejecución
1. Requisitos: JDK 17+, Maven 3.9+, MySQL/MariaDB (puerto 3307 en XAMPP).
2. Ejecutar `scripts/01_crear_bases.sql` (crea `bd_cliente`, `bd_poliza`, `bd_siniestro`).
3. `.\iniciar-todo.ps1` (Eureka 8761, Config 8888, cliente 8081, póliza 8082, siniestro 8083, Gateway 8080).
4. Importar `postman/Seguros_Microservicios.postman_collection.json` (variable `base` = `http://localhost:8080`).
