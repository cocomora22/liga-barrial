package edu.uio.ligabarrial.auth;

/**
 *  - ADMINISTRADOR: CRUD completo (es el único que puede ELIMINAR jugadores).
 *  - DIRIGENTE:     listar, ver, crear y editar jugadores. DELETE -> 403.
 */
public enum Rol {
    ADMINISTRADOR,
    DIRIGENTE
}
