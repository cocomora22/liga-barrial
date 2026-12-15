package edu.uio.ligabarrial.jugador;

import java.time.LocalDate;

/** DTO de SALIDA: incluye el nombre del equipo relacionado (RF2). */
public record JugadorResponse(
        Long id,
        String codigo,
        String nombre,
        String cedula,
        LocalDate fechaNacimiento,
        Integer numeroCamiseta,
        String estado,
        Long equipoId,
        String equipoNombre
) {
}
