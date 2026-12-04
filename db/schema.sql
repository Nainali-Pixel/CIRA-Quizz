-- =====================================================================
-- CIRA-Quizz - Script adaptado para MySQL Server (local)
-- Base de datos MySQL exclusiva para las sedes (solo visible por admin).
-- Usuarios, preguntas y puntajes se almacenan en Firebase (Auth + Firestore).
-- Uso: ejecutar con una cuenta con privilegios administrativos (ej. root)
-- en MySQL Workbench, MySQL Command Line Client o DBeaver.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS cira_quizz
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cira_quizz;

-- Limpiamos tablas anteriores si existían de pruebas previas
DROP TABLE IF EXISTS ubicaciones_admin;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS sedes;

-- ---------------------------------------------------------------------
-- SEDES: sedes de Santo Tomás mostradas en el mapa exclusivo de admin
-- ---------------------------------------------------------------------
CREATE TABLE sedes (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(80)   NOT NULL,
    comuna     VARCHAR(40)   NOT NULL,
    direccion  VARCHAR(150)  NOT NULL,
    latitud    DECIMAL(9, 6) NOT NULL,
    longitud   DECIMAL(9, 6) NOT NULL,
    activa     BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_sedes_nombre UNIQUE (nombre),
    INDEX idx_sedes_comuna (comuna)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- DATOS INICIALES DE SEDES
-- ---------------------------------------------------------------------
INSERT INTO sedes (nombre, comuna, direccion, latitud, longitud) VALUES
    ('Santo Tomás Santiago Centro', 'Santiago',    'Barrio Universitario, cerca de Metro Los Héroes', -33.452500, -70.661700),
    ('Santo Tomás Providencia',     'Providencia', 'Sector Manuel Montt',                              -33.431100, -70.617600),
    ('Santo Tomás San Joaquín',     'San Joaquín', 'Av. Vicuña Mackenna 4835',                         -33.497000, -70.617000),
    ('Santo Tomás Puente Alto',     'Puente Alto', 'Av. Troncal San Francisco 0331',                   -33.599000, -70.574000);

-- ---------------------------------------------------------------------
-- USUARIO DE LECTURA PARA LA APP (solo lectura en sedes)
-- ---------------------------------------------------------------------
DROP USER IF EXISTS 'cira_app'@'%', 'cira_app'@'localhost';
CREATE USER 'cira_app'@'%' IDENTIFIED BY 'cira_clave_local';

GRANT SELECT ON cira_quizz.sedes TO 'cira_app'@'%';
FLUSH PRIVILEGES;

-- Verificación rápida
SELECT * FROM sedes;
