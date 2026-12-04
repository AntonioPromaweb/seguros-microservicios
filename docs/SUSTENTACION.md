# Guía de sustentación individual (5 a 8 minutos)

## 1. ¿Cómo se relacionan clientes, pólizas y siniestros?
- Un **cliente** puede tener varias **pólizas**; una **póliza** pertenece a un cliente (`idCliente`).
- Una póliza puede tener varios **siniestros**; un siniestro pertenece a una póliza (`idPoliza`).
- Flujo de la prueba de aceptación: registrar cliente -> crear póliza -> registrar siniestro.
- Las relaciones se guardan **solo por ID**, no con claves foráneas entre bases.

## 2. ¿Por qué cada microservicio tiene su propia base de datos?
- **Independencia:** cada equipo puede cambiar su esquema sin afectar a los demás.
- **Aislamiento de fallos** y escalado por separado.
- **Bajo acoplamiento:** un servicio nunca lee las tablas de otro; solo usa su API.
- Bases: `bd_cliente`, `bd_poliza`, `bd_siniestro` (más `*_test` para el perfil test).

## 3. ¿Cómo se valida una póliza contra un cliente registrado?
1. El Gateway recibe `POST /api/polizas` y la enruta a `poliza-service` (`lb://poliza-service`).
2. `poliza-service` llama a `http://cliente-service/api/clientes/{id}` (el nombre lo resuelve Eureka).
3. Si el cliente no existe, `cliente-service` responde 404 y `poliza-service` responde **404 "Cliente no encontrado"**.
4. Si existe, se validan las reglas propias (número único, vencimiento posterior al inicio) y se guarda.
- Si `cliente-service` no está disponible, se responde **503**.

## 4. Otros puntos que pueden preguntar
- **Config Server y perfiles:** `dev` (bd local, update), `test` (bd `_test`, create-drop), `prod` (variables de entorno, validate).
- **Gateway:** un solo puerto (8080) y rutas por prefijo `/api/clientes`, `/api/polizas`, `/api/siniestros`.
- **Datos inválidos:** DTO con validaciones -> 400 con detalle por campo.
- **Dificultad:** IntelliJ/Maven (ver CONCLUSIONES.md) y orden de arranque del Config Server.

## Demostración sugerida (en vivo)
1. Eureka con los 4 servicios en UP (`http://localhost:8761`).
2. Postman: crear cliente, crear póliza, crear siniestro, detalle completo.
3. Postman: error 404 (cliente inexistente) y 400 (datos inválidos).
4. SQLyog: los datos en las tres bases.
