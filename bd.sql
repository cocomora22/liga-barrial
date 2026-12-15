-- =====================================================================
-- Tema 9 · Liga deportiva barrial: inscripción de jugadores
-- Ejecutar conectado a la base "liga_barrial" (después de base.sql).
-- Se puede ejecutar varias veces: borra y vuelve a crear las tablas.
-- =====================================================================

DROP TABLE IF EXISTS jugador;
DROP TABLE IF EXISTS equipo;

-- ---------------------------------------------------------------------
-- Tabla relacionada: equipo
-- ---------------------------------------------------------------------
CREATE TABLE equipo (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre         VARCHAR(80) NOT NULL,
    max_jugadores  INTEGER     NOT NULL,
    CONSTRAINT uq_equipo_nombre UNIQUE (nombre),
    CONSTRAINT ck_equipo_max_jugadores CHECK (max_jugadores BETWEEN 5 AND 25)
);

-- ---------------------------------------------------------------------
-- Tabla principal: jugador
-- ---------------------------------------------------------------------
CREATE TABLE jugador (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo            VARCHAR(8)   NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    cedula            VARCHAR(10)  NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,
    numero_camiseta   INTEGER      NOT NULL,
    estado            VARCHAR(12)  NOT NULL DEFAULT 'HABILITADO',
    equipo_id         BIGINT       NOT NULL REFERENCES equipo (id),
    CONSTRAINT uq_jugador_codigo UNIQUE (codigo),
    CONSTRAINT uq_jugador_cedula UNIQUE (cedula),
    -- dos jugadores del mismo equipo no pueden usar el mismo número
    CONSTRAINT uq_jugador_equipo_camiseta UNIQUE (equipo_id, numero_camiseta),
    CONSTRAINT ck_jugador_codigo CHECK (codigo ~ '^JUG-[0-9]{4}$'),
    CONSTRAINT ck_jugador_cedula CHECK (cedula ~ '^[0-9]{10}$'),
    CONSTRAINT ck_jugador_fecha_nacimiento CHECK (fecha_nacimiento > DATE '1900-01-01'),
    CONSTRAINT ck_jugador_numero_camiseta CHECK (numero_camiseta BETWEEN 1 AND 99),
    CONSTRAINT ck_jugador_estado CHECK (estado IN ('HABILITADO', 'SANCIONADO'))
);

CREATE INDEX ix_jugador_equipo ON jugador (equipo_id);

-- ---------------------------------------------------------------------
-- Semilla: 5 equipos y 5 jugadores.
-- "Los Pumas" (max 5) queda LLENO con los 5 jugadores: sirve para
-- provocar el 409 de la regla de negocio en la defensa.
-- ---------------------------------------------------------------------
INSERT INTO equipo (nombre, max_jugadores) VALUES
('Los Pumas',              5),
('Deportivo Chimbacalle', 11),
('Atlético La Magdalena', 15),
('Juventud Solanda',      20),
('Unión Chillogallo',     25);

INSERT INTO jugador (codigo, nombre, cedula, fecha_nacimiento, numero_camiseta, estado, equipo_id) VALUES
('JUG-0001', 'Carlos Andrade',  '1712345678', '1998-03-14', 10, 'HABILITADO', 1),
('JUG-0002', 'Luis Pazmiño',    '1723456789', '2000-07-02',  9, 'HABILITADO', 1),
('JUG-0003', 'Diego Cevallos',  '1734567890', '1995-11-23',  1, 'SANCIONADO', 1),
('JUG-0004', 'Mateo Guerrero',  '1745678901', '2002-01-30',  7, 'HABILITADO', 1),
('JUG-0005', 'Andrés Quishpe',  '1756789012', '1999-09-09',  5, 'HABILITADO', 1);
