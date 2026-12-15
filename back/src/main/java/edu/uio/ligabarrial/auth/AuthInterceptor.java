package edu.uio.ligabarrial.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.uio.ligabarrial.comun.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Se ejecuta ANTES de cada controller de /api/** (excepto el login, ver WebConfig):
 *   1. Sin sesión                              -> 401
 *   2. DELETE /api/v1/jugadores/** sin ser ADMINISTRADOR -> 403
 * Si devuelve false el controller nunca se ejecuta. La seguridad real está aquí, en el back;
 * el front solo oculta el botón.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public AuthInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // preflight CORS
        }

        UsuarioSesion usuario = SesionUtil.usuarioActual(request);
        if (usuario == null) {
            return rechazar(response, HttpServletResponse.SC_UNAUTHORIZED, "No hay una sesión activa. Inicie sesión.");
        }

        if (soloAdministrador(request) && !usuario.esAdministrador()) {
            return rechazar(response, HttpServletResponse.SC_FORBIDDEN,
                    "El rol " + usuario.rol() + " no puede eliminar jugadores; solo el ADMINISTRADOR");
        }
        return true;
    }

    private boolean soloAdministrador(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        return "DELETE".equalsIgnoreCase(request.getMethod()) && ruta.startsWith("/api/v1/jugadores");
    }

    private boolean rechazar(HttpServletResponse response, int status, String mensaje) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), ApiError.of(status, mensaje));
        return false;
    }
}
