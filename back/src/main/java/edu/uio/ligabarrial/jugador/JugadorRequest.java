package edu.uio.ligabarrial.jugador;

import edu.uio.ligabarrial.comun.CedulaEcuatoriana;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO de ENTRADA (POST y PUT). Bean Validation se activa con @Valid en el controller:
 * si algo falla, responde 400 con un mensaje por campo y el Service ni se ejecuta.
 */
public record JugadorRequest(

        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^JUG-\\d{4}$", message = "El código debe tener el formato JUG-0001")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @NotBlank(message = "La cédula es obligatoria")
        @Pattern(regexp = "^\\d{10}$", message = "La cédula debe tener exactamente 10 dígitos")
        @CedulaEcuatoriana
        String cedula,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotNull(message = "El número de camiseta es obligatorio")
        @Min(value = 1, message = "El número de camiseta debe estar entre 1 y 99")
        @Max(value = 99, message = "El número de camiseta debe estar entre 1 y 99")
        Integer numeroCamiseta,

        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "^(HABILITADO|SANCIONADO)$", message = "El estado debe ser HABILITADO o SANCIONADO")
        String estado,

        @NotNull(message = "El equipo es obligatorio")
        @Positive(message = "El equipo no es válido")
        Long equipoId
) {
}
