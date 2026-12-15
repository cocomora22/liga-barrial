package edu.uio.ligabarrial.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticación con HttpSession:
 *   POST /api/v1/auth/login  {"username","password"} -> 200 usuario + cookie JSESSIONID | 400 | 401
 *   GET  /api/v1/auth/me     -> 200 usuario de la sesión | 401
 *   POST /api/v1/auth/logout -> 204 (invalida la sesión)
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public UsuarioSesion login(@Valid @RequestBody LoginRequest datos, HttpServletRequest request) {
        UsuarioSesion usuario = authService.login(datos.username(), datos.password());
        SesionUtil.iniciar(request, usuario);
        return usuario;
    }

    /** AuthInterceptor ya respondió 401 si no hay sesión. */
    @GetMapping("/me")
    public UsuarioSesion me(HttpServletRequest request) {
        return SesionUtil.usuarioActual(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        SesionUtil.cerrar(request);
        return ResponseEntity.noContent().build();
    }
}
