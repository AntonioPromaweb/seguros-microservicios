-- Bases de datos de DEV (una por microservicio). Ejecutar en SQLyog (puerto 3307).
CREATE DATABASE IF NOT EXISTS bd_cliente   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_poliza    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_siniestro CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Bases de datos del perfil TEST (Hibernate las recrea en cada arranque)
CREATE DATABASE IF NOT EXISTS bd_cliente_test   CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_poliza_test    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS bd_siniestro_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
