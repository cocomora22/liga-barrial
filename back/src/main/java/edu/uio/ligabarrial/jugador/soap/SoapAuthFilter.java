package edu.uio.ligabarrial.jugador.soap;

import edu.uio.ligabarrial.auth.AuthService;
import edu.uio.ligabarrial.auth.CredencialesInvalidasException;
import edu.uio.ligabarrial.auth.SesionUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * El servlet de CXF no pasa por el DispatcherServlet, así que AuthInterceptor no lo cubre.
 * Este filtro exige usuario autenticado en /ws/*:
 *   - GET ...?wsdl / ?xsd  -> libre (el contrato WSDL es público para poder importarlo en SoapUI)
 *   - llamadas SOAP (POST) -> sesión activa o cabecera "Authorization: Basic usuario:clave"; si no, 401.
 */
public class SoapAuthFilter extends OncePerRequestFilter {

    private final AuthService authService;

    public SoapAuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (esContrato(request) || SesionUtil.usuarioActual(request) != null || basicValido(request)) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate", "Basic realm=\"liga-barrial\"");
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("401 - Se requiere usuario autenticado (Basic Auth) para invocar el servicio SOAP");
    }

    private boolean esContrato(HttpServletRequest request) {
        String query = request.getQueryString();
        return "GET".equalsIgnoreCase(request.getMethod()) && query != null
                && (query.toLowerCase().startsWith("wsdl") || query.toLowerCase().startsWith("xsd"));
    }

    private boolean basicValido(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Basic ")) {
            return false;
        }
        try {
            String[] partes = new String(Base64.getDecoder().decode(header.substring(6)), StandardCharsets.UTF_8).split(":", 2);
            authService.login(partes[0], partes.length > 1 ? partes[1] : "");
            return true;
        } catch (CredencialesInvalidasException | IllegalArgumentException e) {
            return false;
        }
    }
}
