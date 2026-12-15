package edu.uio.ligabarrial.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Login contra la tabla usuarios. El mismo mensaje para "no existe" y "clave incorrecta"
 * para no revelar qué usuarios existen.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String CREDENCIALES = "Usuario o contraseña incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordHasher passwordHasher;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, PasswordHasher passwordHasher) {
        this.usuarioRepository = usuarioRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioSesion login(String username, String password) {
        Usuario u = usuarioRepository.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new CredencialesInvalidasException(CREDENCIALES));
        if (!passwordHasher.coincide(password, u.getPassword())) {
            throw new CredencialesInvalidasException(CREDENCIALES);
        }
        if (!Boolean.TRUE.equals(u.getActivo())) {
            throw new CredencialesInvalidasException("El usuario está desactivado");
        }
        return new UsuarioSesion(u.getId(), u.getUsername(), u.getNombre(), u.getRol().name());
    }
}
