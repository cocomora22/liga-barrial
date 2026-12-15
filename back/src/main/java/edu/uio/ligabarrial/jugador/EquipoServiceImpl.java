package edu.uio.ligabarrial.jugador;

import edu.uio.ligabarrial.comun.RecursoNoEncontradoException;
import edu.uio.ligabarrial.comun.ReglaNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EquipoServiceImpl implements EquipoService {

    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;

    public EquipoServiceImpl(EquipoRepository equipoRepository, JugadorRepository jugadorRepository) {
        this.equipoRepository = equipoRepository;
        this.jugadorRepository = jugadorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipoResponse> listar() {
        Map<Long, Long> inscritos = new HashMap<>();
        for (Object[] fila : jugadorRepository.contarPorEquipo()) {
            inscritos.put((Long) fila[0], (Long) fila[1]);
        }
        return equipoRepository.findAllByOrderByNombreAsc().stream()
                .map(e -> new EquipoResponse(e.getId(), e.getNombre(), e.getMaxJugadores(), inscritos.getOrDefault(e.getId(), 0L)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipoResponse buscarPorId(Long id) {
        Equipo e = equipoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el equipo con id " + id));
        return new EquipoResponse(e.getId(), e.getNombre(), e.getMaxJugadores(), jugadorRepository.countByEquipoId(id));
    }

    /** Nombre repetido (sin importar mayúsculas) -> 409. El rango 5..25 ya lo validó @Valid (400). */
    @Override
    @Transactional
    public EquipoResponse crear(EquipoRequest r) {
        String nombre = r.nombre().trim();
        if (equipoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un equipo con el nombre " + nombre);
        }
        Equipo equipo = new Equipo();
        equipo.setNombre(nombre);
        equipo.setMaxJugadores(r.maxJugadores());
        Equipo guardado = equipoRepository.saveAndFlush(equipo);
        return new EquipoResponse(guardado.getId(), guardado.getNombre(), guardado.getMaxJugadores(), 0L);
    }
}
