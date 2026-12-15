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
-- Semilla: 5 equipos y 39 jugadores; cada equipo tiene entre 5 y su máximo (5..25).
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
('JUG-0001', 'Carlos Andrade',  '1712345675', '1998-03-14', 10, 'HABILITADO', 1),
('JUG-0002', 'Luis Pazmiño',    '1723456784', '2000-07-02',  9, 'HABILITADO', 1),
('JUG-0003', 'Diego Cevallos',  '1734567892', '1995-11-23',  1, 'SANCIONADO', 1),
('JUG-0004', 'Mateo Guerrero',  '1745678902', '2002-01-30',  7, 'HABILITADO', 1),
('JUG-0005', 'Andrés Quishpe',  '1756789010', '1999-09-09',  5, 'HABILITADO', 1),
-- Deportivo Chimbacalle (5 de 11)
('JUG-0006', 'Javier Toapanta', '1767890120', '1997-04-18', 10, 'HABILITADO', 2),
('JUG-0007', 'Kevin Chicaiza',  '1778901239', '2001-06-25',  1, 'HABILITADO', 2),
('JUG-0008', 'Bryan Morocho',   '1789012349', '2003-02-11',  4, 'SANCIONADO', 2),
('JUG-0009', 'Santiago Vélez',  '1790123457', '1996-12-05',  8, 'HABILITADO', 2),
('JUG-0010', 'Jorge Simbaña',   '1701234567', '1994-08-30', 11, 'HABILITADO', 2),
-- Atlético La Magdalena (4 de 15)
('JUG-0011', 'Daniel Caiza',    '1712300019', '2000-10-14',  9, 'HABILITADO', 3),
('JUG-0012', 'Ricardo Lema',    '1712300027', '1998-05-07',  6, 'HABILITADO', 3),
('JUG-0013', 'Fernando Yánez',  '1712300035', '1995-03-21', 23, 'SANCIONADO', 3),
('JUG-0014', 'Pablo Cando',     '1712300043', '2002-11-02', 12, 'HABILITADO', 3),
-- Juventud Solanda (3 de 20)
('JUG-0015', 'Esteban Pilco',   '1712300050', '1999-01-19',  7, 'HABILITADO', 4),
('JUG-0016', 'Cristian Tipán',  '1712300068', '2004-07-08', 14, 'HABILITADO', 4),
('JUG-0017', 'Marco Gualoto',   '1712300076', '1993-09-27',  3, 'HABILITADO', 4),
-- Unión Chillogallo (3 de 25)
('JUG-0018', 'Alexis Changoluisa', '1712300084', '2001-04-04', 10, 'HABILITADO', 5),
('JUG-0019', 'Wilson Quinga',   '1712300092', '1997-06-16', 2,  'SANCIONADO', 5),
('JUG-0020', 'Héctor Paucar',   '1712300100', '2000-12-24', 20, 'HABILITADO', 5),
-- Completan el mínimo de 5 jugadores por equipo
-- Deportivo Chimbacalle (7 de 11)
('JUG-0021', 'Óscar Guamán',    '1712300118', '1998-02-09',  5, 'HABILITADO', 2),
('JUG-0022', 'Iván Tituaña',    '1712300126', '2002-08-17',  7, 'HABILITADO', 2),
-- Atlético La Magdalena (8 de 15)
('JUG-0023', 'Gabriel Ortiz',   '1712300134', '1996-05-29',  1, 'HABILITADO', 3),
('JUG-0024', 'Adrián Llumiquinga', '1712300142', '2003-03-03', 4, 'HABILITADO', 3),
('JUG-0025', 'Sebastián Cueva', '1712300159', '1999-10-21', 10, 'HABILITADO', 3),
('JUG-0026', 'Nicolás Haro',    '1712300167', '2001-01-12', 15, 'SANCIONADO', 3),
-- Juventud Solanda (9 de 20)
('JUG-0027', 'Joel Collaguazo', '1712300175', '2004-04-26',  1, 'HABILITADO', 4),
('JUG-0028', 'Miguel Aldaz',    '1712300183', '1995-07-13',  5, 'HABILITADO', 4),
('JUG-0029', 'David Sangucho',  '1712300191', '2000-09-01',  9, 'HABILITADO', 4),
('JUG-0030', 'Raúl Chiluisa',   '1712300209', '1997-11-30', 10, 'SANCIONADO', 4),
('JUG-0031', 'Erick Cabrera',   '1712300217', '2003-06-06', 11, 'HABILITADO', 4),
('JUG-0032', 'Luis Ushiña',     '1712300225', '1998-12-15', 21, 'HABILITADO', 4),
-- Unión Chillogallo (10 de 25)
('JUG-0033', 'Franklin Topón',  '1712300233', '1994-02-22',  1, 'HABILITADO', 5),
('JUG-0034', 'Jonathan Iza',    '1712300241', '2001-09-10',  5, 'HABILITADO', 5),
('JUG-0035', 'Mauricio Tasiguano', '1712300258', '1996-03-18', 6, 'HABILITADO', 5),
('JUG-0036', 'Patricio Vaca',   '1712300266', '2002-05-05',  8, 'HABILITADO', 5),
('JUG-0037', 'Edison Lincango', '1712300274', '1999-08-08',  9, 'SANCIONADO', 5),
('JUG-0038', 'Henry Farinango', '1712300282', '2000-10-27', 11, 'HABILITADO', 5),
('JUG-0039', 'Steven Masapanta', '1712300290', '2004-01-31', 17, 'HABILITADO', 5);
