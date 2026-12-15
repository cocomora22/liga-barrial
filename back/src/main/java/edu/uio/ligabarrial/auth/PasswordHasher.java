package edu.uio.ligabarrial.auth;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Component;

/** BCrypt: en la tabla se guarda solo el hash ($2a$10$...), que incluye una sal aleatoria. */
@Component
public class PasswordHasher {

    public String cifrar(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public boolean coincide(String password, String hash) {
        try {
            return hash != null && BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false; // lo guardado no es un hash BCrypt válido
        }
    }
}
