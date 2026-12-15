package edu.uio.ligabarrial.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Lee y escribe el usuario autenticado en la HttpSession (atributo "usuario"). */
public final class SesionUtil {

    public static final String ATRIBUTO_USUARIO = "usuario";

    private SesionUtil() {
    }

    /** Usuario de la sesión actual o null (no crea sesión nueva). */
    public static UsuarioSesion usuarioActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        Object usuario = sesion == null ? null : sesion.getAttribute(ATRIBUTO_USUARIO);
        return usuario instanceof UsuarioSesion u ? u : null;
    }

    /** Guarda el usuario y cambia el id de sesión (evita "session fixation"). */
    public static void iniciar(HttpServletRequest request, UsuarioSesion usuario) {
        HttpSession sesion = request.getSession(true);
        request.changeSessionId();
        sesion.setAttribute(ATRIBUTO_USUARIO, usuario);
    }

    public static void cerrar(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }
}
