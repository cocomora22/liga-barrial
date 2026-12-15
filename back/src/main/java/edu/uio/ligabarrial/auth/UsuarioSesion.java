package edu.uio.ligabarrial.auth;

import java.io.Serializable;

/**
 * Usuario autenticado SIN contraseña. Es lo que devuelve el login y lo que se guarda
 * en la HttpSession (atributo "usuario"); por eso es Serializable.
 */
public record UsuarioSesion(Long id, String username, String nombre, String rol) implements Serializable {

    public boolean esAdministrador() {
        return Rol.ADMINISTRADOR.name().equals(rol);
    }
}
