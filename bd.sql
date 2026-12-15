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
-- Semilla: 5 equipos y 20 jugadores repartidos entre los 5 equipos.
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
('JUG-0005', 'Andrés Quishpe',  '1756789012', '1999-09-09',  5, 'HABILITADO', 1),
-- Deportivo Chimbacalle (5 de 11)
('JUG-0006', 'Javier Toapanta', '1767890123', '1997-04-18', 10, 'HABILITADO', 2),
('JUG-0007', 'Kevin Chicaiza',  '1778901234', '2001-06-25',  1, 'HABILITADO', 2),
('JUG-0008', 'Bryan Morocho',   '1789012345', '2003-02-11',  4, 'SANCIONADO', 2),
('JUG-0009', 'Santiago Vélez',  '1790123456', '1996-12-05',  8, 'HABILITADO', 2),
('JUG-0010', 'Jorge Simbaña',   '1701234567', '1994-08-30', 11, 'HABILITADO', 2),
-- Atlético La Magdalena (4 de 15)
('JUG-0011', 'Daniel Caiza',    '1712340001', '2000-10-14',  9, 'HABILITADO', 3),
('JUG-0012', 'Ricardo Lema',    '1712340002', '1998-05-07',  6, 'HABILITADO', 3),
('JUG-0013', 'Fernando Yánez',  '1712340003', '1995-03-21', 23, 'SANCIONADO', 3),
('JUG-0014', 'Pablo Cando',     '1712340004', '2002-11-02', 12, 'HABILITADO', 3),
-- Juventud Solanda (3 de 20)
('JUG-0015', 'Esteban Pilco',   '1712340005', '1999-01-19',  7, 'HABILITADO', 4),
('JUG-0016', 'Cristian Tipán',  '1712340006', '2004-07-08', 14, 'HABILITADO', 4),
('JUG-0017', 'Marco Gualoto',   '1712340007', '1993-09-27',  3, 'HABILITADO', 4),
-- Unión Chillogallo (3 de 25)
('JUG-0018', 'Alexis Changoluisa', '1712340008', '2001-04-04', 10, 'HABILITADO', 5),
('JUG-0019', 'Wilson Quinga',   '1712340009', '1997-06-16', 2,  'SANCIONADO', 5),
('JUG-0020', 'Héctor Paucar',   '1712340010', '2000-12-24', 20, 'HABILITADO', 5);
