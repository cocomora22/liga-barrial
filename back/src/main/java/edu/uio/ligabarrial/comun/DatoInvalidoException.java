package edu.uio.ligabarrial.comun;

/**
 * Un campo tiene un formato correcto pero un valor que no sirve (p. ej. equipoId que no existe) -> 400,
 * con el mismo formato de "errores por campo" que Bean Validation.
 */
public class DatoInvalidoException extends RuntimeException {

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
