package edu.uio.ligabarrial.comun;

import edu.uio.ligabarrial.auth.CredencialesInvalidasException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce las excepciones a códigos HTTP con el JSON ApiError. Ningún controller tiene try/catch.
 *   400 validación · 401 login fallido · 404 no existe · 409 regla de negocio / UNIQUE / CHECK · 500 inesperado
 * (401 sin sesión y 403 sin rol los responde AuthInterceptor antes de llegar al controller.)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** @Valid encontró campos incorrectos -> 400 con un mensaje por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException e) {
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(err -> {
            // si el campo está vacío gana el mensaje de "obligatorio"
            boolean obligatorio = "NotBlank".equals(err.getCode()) || "NotNull".equals(err.getCode());
            if (obligatorio) {
                errores.put(err.getField(), err.getDefaultMessage());
            } else {
                errores.putIfAbsent(err.getField(), err.getDefaultMessage());
            }
        });
        return responder(HttpStatus.BAD_REQUEST, "Datos inválidos", errores);
    }

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<ApiError> datoInvalido(DatoInvalidoException e) {
        return responder(HttpStatus.BAD_REQUEST, "Datos inválidos", Map.of(e.getCampo(), e.getMessage()));
    }

    /** JSON mal formado o tipo incorrecto ("numeroCamiseta": "abc", fecha inválida) -> 400 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> jsonInvalido() {
        return responder(HttpStatus.BAD_REQUEST, "El JSON enviado no es válido (revise números y fechas AAAA-MM-DD)", null);
    }

    /** /api/v1/jugadores/abc -> 400 */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> tipoIncorrecto(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El valor de '" + e.getName() + "' no es válido: " + e.getValue(), null);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> noEncontrado(RecursoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    /** Regla de negocio del Service -> 409 */
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiError> reglaNegocio(ReglaNegocioException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    /**
     * ÚLTIMA BARRERA: si algo pasó las validaciones del Service pero la BD lo rechaza
     * (UNIQUE, CHECK o FK), se responde 409 con un mensaje claro y NO un 500.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> restriccionBd(DataIntegrityViolationException e) {
        String detalle = String.valueOf(e.getMostSpecificCause().getMessage());
        log.warn("Restricción de BD violada: {}", detalle);
        return responder(HttpStatus.CONFLICT, mensajeRestriccion(detalle), null);
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ApiError> credenciales(CredencialesInvalidasException e) {
        return responder(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> metodo(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED, "Método " + e.getMethod() + " no permitido en esta ruta", null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> tipoContenido() {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Envíe el cuerpo en JSON (Content-Type: application/json)", null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> rutaInexistente() {
        return responder(HttpStatus.NOT_FOUND, "La ruta no existe", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inesperado(Exception e) {
        log.error("Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", null);
    }

    /** Traduce el nombre de la restricción de PostgreSQL (ver bd.sql) a un mensaje para el usuario. */
    private String mensajeRestriccion(String detalle) {
        if (detalle.contains("uq_jugador_codigo")) return "Ya existe un jugador con ese código";
        if (detalle.contains("uq_jugador_cedula")) return "Ya existe un jugador con esa cédula";
        if (detalle.contains("uq_jugador_equipo_camiseta")) return "Ese número de camiseta ya está ocupado en el equipo";
        if (detalle.contains("ck_jugador_")) return "Algún dato del jugador está fuera del rango permitido por la base de datos";
        if (detalle.contains("jugador_equipo_id_fkey")) return "El equipo indicado no existe";
        if (detalle.contains("uq_equipo_nombre")) return "Ya existe un equipo con ese nombre";
        if (detalle.contains("ck_equipo_max_jugadores")) return "El máximo de jugadores debe estar entre 5 y 25";
        return "La operación viola una restricción de la base de datos";
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String mensaje, Map<String, String> errores) {
        return ResponseEntity.status(status).body(ApiError.of(status.value(), mensaje, errores));
    }
}
