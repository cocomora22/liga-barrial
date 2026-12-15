package edu.uio.ligabarrial.jugador;

/** Para el select del formulario: el front muestra "Los Pumas (5/5)". */
public record EquipoResponse(Long id, String nombre, Integer maxJugadores, long inscritos) {
}
