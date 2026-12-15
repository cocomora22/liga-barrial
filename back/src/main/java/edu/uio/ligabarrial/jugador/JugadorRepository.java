package edu.uio.ligabarrial.jugador;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    /** Listado con el equipo cargado en la misma consulta (JOIN, sin N+1). */
    @EntityGraph(attributePaths = "equipo")
    List<Jugador> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "equipo")
    Optional<Jugador> findConEquipoById(Long id);

    @EntityGraph(attributePaths = "equipo")
    Optional<Jugador> findByCodigo(String codigo);

    long countByEquipoId(Long equipoId);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    boolean existsByCedula(String cedula);

    boolean existsByCedulaAndIdNot(String cedula, Long id);

    boolean existsByEquipoIdAndNumeroCamiseta(Long equipoId, Integer numeroCamiseta);

    boolean existsByEquipoIdAndNumeroCamisetaAndIdNot(Long equipoId, Integer numeroCamiseta, Long id);

    /** Cuántos jugadores tiene cada equipo: [equipoId, total] */
    @Query("select j.equipo.id, count(j) from Jugador j group by j.equipo.id")
    List<Object[]> contarPorEquipo();
}
