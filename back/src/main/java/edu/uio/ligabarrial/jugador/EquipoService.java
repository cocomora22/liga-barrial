package edu.uio.ligabarrial.jugador;

import java.util.List;

public interface EquipoService {
    List<EquipoResponse> listar();

    EquipoResponse buscarPorId(Long id);

    EquipoResponse crear(EquipoRequest request);
}
