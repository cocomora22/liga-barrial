package edu.uio.ligabarrial.jugador;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {

    List<Equipo> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    /**
     * SELECT ... FOR UPDATE: bloquea la fila del equipo hasta que termine la transacción.
     * Así, si dos personas inscriben al mismo tiempo el último cupo, la segunda espera y
     * al contar ya ve al primer jugador (evita superar max_jugadores por concurrencia).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Equipo e where e.id = :id")
    Optional<Equipo> findByIdParaInscribir(@Param("id") Long id);
}
