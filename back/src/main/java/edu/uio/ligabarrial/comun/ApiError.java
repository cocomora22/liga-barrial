package edu.uio.ligabarrial.comun;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato ÚNICO de los errores de la API (400, 401, 403, 404, 409, 500):
 * {"status":409,"mensaje":"El equipo ... ya está lleno","errores":null,"fecha":"..."}
 * "errores" (campo -> mensaje) solo viene cuando falla la validación de campos (400).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        int status,
        String mensaje,
        Map<String, String> errores,
        LocalDateTime fecha
) {
    public static ApiError of(int status, String mensaje) {
        return new ApiError(status, mensaje, null, LocalDateTime.now());
    }

    public static ApiError of(int status, String mensaje, Map<String, String> errores) {
        return new ApiError(status, mensaje, errores, LocalDateTime.now());
    }
}
