package edu.uio.ligabarrial.jugador;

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
}
