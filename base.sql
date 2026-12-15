-- =====================================================================
-- Liga Deportiva Barrial · PROYECTO BASE (usuarios para el login)
-- 1) Conectado a "postgres":   CREATE DATABASE liga_barrial;
-- 2) Conectado a "liga_barrial": ejecutar este archivo y luego bd.sql
-- Se puede ejecutar varias veces: borra y vuelve a crear la tabla.
-- =====================================================================

DROP TABLE IF EXISTS usuarios CASCADE;

-- password = hash BCrypt (nunca texto plano)
-- rol: ADMINISTRADOR (puede eliminar) | DIRIGENTE (todo menos eliminar)
CREATE TABLE usuarios (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(100) NOT NULL,
    rol       VARCHAR(20)  NOT NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_usuarios_username UNIQUE (username),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('ADMINISTRADOR', 'DIRIGENTE'))
);

-- Usuarios de prueba:
--   admin     / Admin2026      -> ADMINISTRADOR
--   dirigente / Dirigente2026  -> DIRIGENTE
INSERT INTO usuarios (nombre, username, password, rol) VALUES
('Administrador de la Liga', 'admin',     '$2a$10$CSoBDV9hVe/jUZRKXw8IxuTU3/Zv4PFekuHGHBH54.MnBrFNsdcLi', 'ADMINISTRADOR'),
('Dirigente de Equipo',      'dirigente', '$2a$10$3Pds63/ikDk2szluxsFD4ueamNEAPJh1TPpHWQz/7Vm.VbXuEx0d6', 'DIRIGENTE');
