-- Esquema de referencia. En dev/test Hibernate crea las tablas solo.
-- En el perfil prod (ddl-auto: validate) las tablas deben existir: ejecutar este script antes.

USE bd_cliente;
CREATE TABLE IF NOT EXISTS clientes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombres   VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  dni       VARCHAR(8)   NOT NULL UNIQUE,
  correo    VARCHAR(120) NOT NULL,
  telefono  VARCHAR(9)
);

USE bd_poliza;
CREATE TABLE IF NOT EXISTS polizas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero            VARCHAR(30) NOT NULL UNIQUE,
  tipo_seguro       VARCHAR(60) NOT NULL,
  fecha_inicio      DATE NOT NULL,
  fecha_vencimiento DATE NOT NULL,
  monto_asegurado   DECIMAL(12,2) NOT NULL,
  id_cliente        BIGINT NOT NULL,
  estado            VARCHAR(20) NOT NULL
);

USE bd_siniestro;
CREATE TABLE IF NOT EXISTS siniestros (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  numero_reporte  VARCHAR(30) NOT NULL UNIQUE,
  descripcion     VARCHAR(500) NOT NULL,
  fecha           DATE NOT NULL,
  id_poliza       BIGINT NOT NULL,
  monto_estimado  DECIMAL(12,2) NOT NULL,
  estado          VARCHAR(20) NOT NULL
);
