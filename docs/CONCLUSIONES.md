# Conclusiones - Laboratorio 24: Sistema de gestión de seguros

**Autor:** Luis Antonio Vasquez Flores

1. **Arquitectura de microservicios.** Separar el sistema en `cliente-service`, `poliza-service` y `siniestro-service` permitió que cada servicio tenga una única responsabilidad, su propio puerto (8081, 8082 y 8083) y su propia base de datos (`bd_cliente`, `bd_poliza`, `bd_siniestro`). Así un cambio en un servicio no obliga a modificar los demás.

2. **Descubrimiento y comunicación entre servicios.** Con Eureka Server, los servicios se registran por nombre y se llaman entre sí sin direcciones fijas (`http://cliente-service`, `http://poliza-service`) usando un `RestClient` con `@LoadBalanced`. Al registrar una póliza se valida que el cliente exista y, al registrar un siniestro, que la póliza exista.

3. **Configuración centralizada y punto de entrada único.** El Config Server entrega la configuración desde archivos YAML con perfiles `dev`, `test` y `prod` (cambian la base de datos, el modo de Hibernate y las credenciales), y el API Gateway expone todo desde un solo puerto (8080) con rutas `lb://`.

4. **Persistencia y validaciones.** Con Spring Data JPA e Hibernate los datos se guardan en MySQL y se comprobó en SQLyog. Los DTO con Bean Validation y un manejador global de excepciones devuelven códigos HTTP claros: 400 (datos inválidos), 404 (recurso inexistente), 409 (DNI o número duplicado, fechas incorrectas) y 503 (servicio dependiente no disponible).

5. **Integridad entre servicios sin claves foráneas.** Como las bases son independientes, las relaciones se guardan solo como identificadores (`idCliente`, `idPoliza`) y la consistencia se garantiza consultando al otro servicio en cada operación, que es el enfoque propio de los microservicios.

## Dificultad encontrada y solución

**Dificultad:** al comenzar, IntelliJ IDEA no importaba los proyectos Maven y mostraba errores como `ArtifactHandlerManager` (Guice), `JVM target 5` y `Connection reset`.

**Solución:** se actualizó IntelliJ IDEA por completo (había plugins más nuevos que el IDE), se instaló Maven 3.9.16 y se verificó cada proyecto compilando por terminal con `mvn clean package -DskipTests` hasta obtener `BUILD SUCCESS`. Después, el Config Server fallaba porque la variable `SPRING_PROFILES_ACTIVE=dev` anulaba su perfil `native`; se resolvió usando `spring.profiles.include: native` y un orden de arranque correcto (Eureka, Config Server, servicios y Gateway).
