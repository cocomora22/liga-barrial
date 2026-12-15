package edu.uio.ligabarrial.comun;

/** Se viola una regla de negocio o un dato que debe ser único -> 409 Conflict. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
