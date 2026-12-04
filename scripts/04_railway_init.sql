-- Inicializacion de Railway (PROD): bases y tablas. Ejecutar en la consola del servicio MySQL.
CREATE DATABASE IF NOT EXISTS bd_cliente   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_poliza    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_siniestro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;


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
