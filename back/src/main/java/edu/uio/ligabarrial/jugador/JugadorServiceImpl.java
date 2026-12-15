package edu.uio.ligabarrial.jugador;

import edu.uio.ligabarrial.comun.DatoInvalidoException;
import edu.uio.ligabarrial.comun.RecursoNoEncontradoException;
import edu.uio.ligabarrial.comun.ReglaNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * REGLA DE NEGOCIO (Tema 9): no se puede inscribir un jugador en un equipo que ya tiene
 * max_jugadores -> 409. Vive aquí (y no en el controller ni solo en el front) para que se cumpla
 * venga la petición de REST, de SOAP o de cualquier otro cliente.
 *
 * Barreras, en orden:  1) Bean Validation en el DTO (400)  2) este Service (409)
 *                      3) UNIQUE / CHECK de la BD (409 en GlobalExceptionHandler).
 */
@Service
public class JugadorServiceImpl implements JugadorService {

    private final JugadorRepository jugadorRepository;
    private final EquipoRepository equipoRepository;

    public JugadorServiceImpl(JugadorRepository jugadorRepository, EquipoRepository equipoRepository) {
        this.jugadorRepository = jugadorRepository;
        this.equipoRepository = equipoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JugadorResponse> listar() {
        return jugadorRepository.findAllByOrderByIdAsc().stream().map(JugadorMapper::aResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JugadorResponse buscarPorId(Long id) {
        return JugadorMapper.aResponse(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public JugadorResponse buscarPorCodigo(String codigo) {
        String limpio = codigo == null ? "" : codigo.trim().toUpperCase();
        return jugadorRepository.findByCodigo(limpio)
                .map(JugadorMapper::aResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un jugador con el código " + limpio));
    }

    @Override
    @Transactional
    public JugadorResponse crear(JugadorRequest r) {
        String codigo = r.codigo().trim().toUpperCase();
        if (jugadorRepository.existsByCodigo(codigo)) {
            throw new ReglaNegocioException("Ya existe un jugador con el código " + codigo);
        }
        if (jugadorRepository.existsByCedula(r.cedula())) {
            throw new ReglaNegocioException("Ya existe un jugador con la cédula " + r.cedula());
        }

        Equipo equipo = equipoBloqueado(r.equipoId());
        validarCupo(equipo);
        if (jugadorRepository.existsByEquipoIdAndNumeroCamiseta(equipo.getId(), r.numeroCamiseta())) {
            throw camisetaOcupada(r.numeroCamiseta(), equipo);
        }

        Jugador jugador = new Jugador();
        JugadorMapper.copiar(r, jugador, equipo);
        return JugadorMapper.aResponse(jugadorRepository.saveAndFlush(jugador));
    }

    @Override
    @Transactional
    public JugadorResponse actualizar(Long id, JugadorRequest r) {
        Jugador jugador = obtener(id);

        String codigo = r.codigo().trim().toUpperCase();
        if (jugadorRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ReglaNegocioException("Ya existe otro jugador con el código " + codigo);
        }
        if (jugadorRepository.existsByCedulaAndIdNot(r.cedula(), id)) {
            throw new ReglaNegocioException("Ya existe otro jugador con la cédula " + r.cedula());
        }

        Equipo equipo;
        boolean cambiaDeEquipo = !Objects.equals(jugador.getEquipo().getId(), r.equipoId());
        if (cambiaDeEquipo) {
            // Pasar a otro equipo es una inscripción nueva en ese equipo: se aplica la regla del cupo
            equipo = equipoBloqueado(r.equipoId());
            validarCupo(equipo);
        } else {
            equipo = jugador.getEquipo();
        }
        if (jugadorRepository.existsByEquipoIdAndNumeroCamisetaAndIdNot(equipo.getId(), r.numeroCamiseta(), id)) {
            throw camisetaOcupada(r.numeroCamiseta(), equipo);
        }

        JugadorMapper.copiar(r, jugador, equipo);
        return JugadorMapper.aResponse(jugadorRepository.saveAndFlush(jugador));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        jugadorRepository.delete(obtener(id));
    }

    // ------------------------------------------------------------------

    /** La regla del tema: si el equipo ya está lleno -> 409. */
    private void validarCupo(Equipo equipo) {
        long inscritos = jugadorRepository.countByEquipoId(equipo.getId());
        if (inscritos >= equipo.getMaxJugadores()) {
            throw new ReglaNegocioException("El equipo " + equipo.getNombre() + " ya tiene " + inscritos + " de "
                    + equipo.getMaxJugadores() + " jugadores (máximo permitido). No se puede inscribir otro jugador.");
        }
    }

    private Equipo equipoBloqueado(Long equipoId) {
        return equipoRepository.findByIdParaInscribir(equipoId)
                .orElseThrow(() -> new DatoInvalidoException("equipoId", "El equipo con id " + equipoId + " no existe"));
    }

    private Jugador obtener(Long id) {
        return jugadorRepository.findConEquipoById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el jugador con id " + id));
    }

    private ReglaNegocioException camisetaOcupada(Integer numero, Equipo equipo) {
        return new ReglaNegocioException("La camiseta número " + numero + " ya está ocupada en el equipo " + equipo.getNombre());
    }
}
