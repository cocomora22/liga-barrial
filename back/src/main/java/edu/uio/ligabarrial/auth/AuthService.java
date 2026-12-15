package edu.uio.ligabarrial.auth;

public interface AuthService {
    /** Verifica usuario y contraseña; lanza CredencialesInvalidasException (401) si no coinciden. */
    UsuarioSesion login(String username, String password);
}
