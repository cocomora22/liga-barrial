package edu.uio.ligabarrial.jugador;

import java.util.List;

/**
 * Lógica de jugadores. La usan el controller REST y el endpoint SOAP (el MISMO Service).
 * Se inyecta por constructor como interfaz (principio D de SOLID: depender de abstracciones).
 */
public interface JugadorService {

    List<JugadorResponse> listar();

    JugadorResponse buscarPorId(Long id);

    JugadorResponse buscarPorCodigo(String codigo);

    JugadorResponse crear(JugadorRequest request);

    JugadorResponse actualizar(Long id, JugadorRequest request);

    void eliminar(Long id);
}
