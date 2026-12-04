# Despliegue en Railway

Plataforma: **Railway** (build desde GitHub con `Dockerfile` en cada carpeta). Servicios: MySQL, eureka-server, config-server, cliente-service, poliza-service, siniestro-service, api-gateway.

## Orden de despliegue
1. MySQL (plugin de Railway) y crear las bases con `scripts/01_crear_bases.sql` y `scripts/02_tablas_prod.sql` (conexion por el TCP Proxy publico).
2. `eureka-server` y `config-server` (Root Directory = su carpeta; sin variables).
3. `cliente-service`, `poliza-service`, `siniestro-service`, `api-gateway`.

> El nombre del servicio en Railway debe ser exactamente el de la carpeta (el DNS privado es `<nombre>.railway.internal`).

## Variables (cliente, poliza, siniestro y gateway)
| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `CONFIG_SERVER_URL` | `http://config-server.railway.internal:8888` |
| `EUREKA_URL` | `http://eureka-server.railway.internal:8761/eureka/` |

Solo cliente, poliza y siniestro (base de datos):
| Variable | Valor |
|---|---|
| `DB_HOST` | `${{MySQL.MYSQLHOST}}` |
| `DB_PORT` | `${{MySQL.MYSQLPORT}}` |
| `DB_USER` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |

## Acceso publico
Solo el `api-gateway` tiene dominio publico (Settings > Networking > Generate Domain, puerto 8080). Los demas servicios usan la red privada.
En Postman cambiar la variable `base` por `https://<dominio-del-gateway>`.
