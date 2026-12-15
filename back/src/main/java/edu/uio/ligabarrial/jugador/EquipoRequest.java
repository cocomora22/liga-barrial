package edu.uio.ligabarrial.jugador;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTO de ENTRADA para crear un equipo (POST /api/v1/equipos). Mismos límites que el CHECK de la BD. */
public record EquipoRequest(

        @NotBlank(message = "El nombre del equipo es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @NotNull(message = "El máximo de jugadores es obligatorio")
        @Min(value = 5, message = "Un equipo debe permitir mínimo 5 jugadores")
        @Max(value = 25, message = "Un equipo puede tener máximo 25 jugadores")
        Integer maxJugadores
) {
}
