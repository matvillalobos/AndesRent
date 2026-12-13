-- =====================================================================
--  AndesRent - Script de creación de la base de datos (MySQL 8)
--  Ejecutar completo en MySQL Workbench antes de abrir la aplicación.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS andesrent
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE andesrent;

-- Entidad relacionada: un cliente puede tener varios equipos (1 a N)
CREATE TABLE IF NOT EXISTS cliente (
    rut       VARCHAR(10) NOT NULL,
    nombre    VARCHAR(80) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    PRIMARY KEY (rut)
);

-- Datos comunes a todos los equipos (clase padre Equipo)
CREATE TABLE IF NOT EXISTS equipo (
    codigo         CHAR(6)  NOT NULL,
    tipo           ENUM('Carpa','Mochila','Bicicleta') NOT NULL,
    marca          VARCHAR(40) NOT NULL,
    dias_arriendo  TINYINT UNSIGNED NOT NULL,
    estado         ENUM('Reservado','En arriendo','Devuelto') NOT NULL DEFAULT 'Reservado',
    imagen         LONGBLOB NOT NULL,
    rut_cliente    VARCHAR(10) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_equipo_dias CHECK (dias_arriendo BETWEEN 1 AND 30)
);

-- Datos propios de cada tipo (clases hijas Carpa, Mochila, Bicicleta)
CREATE TABLE IF NOT EXISTS carpa (
    codigo              CHAR(6) NOT NULL,
    capacidad_personas  TINYINT UNSIGNED NOT NULL,
    estacion            ENUM('Verano','Invierno','Tres estaciones') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_carpa_equipo FOREIGN KEY (codigo) REFERENCES equipo (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_carpa_capacidad CHECK (capacidad_personas BETWEEN 1 AND 8)
);

CREATE TABLE IF NOT EXISTS mochila (
    codigo  CHAR(6) NOT NULL,
    litros  SMALLINT UNSIGNED NOT NULL,
    uso     ENUM('Trekking','Montañismo','Urbana') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_mochila_equipo FOREIGN KEY (codigo) REFERENCES equipo (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_mochila_litros CHECK (litros BETWEEN 20 AND 100)
);

CREATE TABLE IF NOT EXISTS bicicleta (
    codigo      CHAR(6) NOT NULL,
    rodado      TINYINT UNSIGNED NOT NULL,
    suspension  ENUM('Rígida','Delantera','Doble') NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_bicicleta_equipo FOREIGN KEY (codigo) REFERENCES equipo (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_bicicleta_rodado CHECK (rodado BETWEEN 24 AND 29)
);

-- Clientes de prueba (datos ficticios)
INSERT IGNORE INTO cliente (rut, nombre, telefono) VALUES
    ('11111111-1', 'Camila Rojas Soto',   '912345678'),
    ('22222222-2', 'Diego Fuentes Lara',  '987654321'),
    ('33333333-3', 'Valentina Pino Mora', '955512345');
