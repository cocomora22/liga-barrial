package edu.uio.ligabarrial.jugador;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller DELGADO: recibe HTTP, valida el DTO con @Valid y delega todo al Service.
 *   GET    /api/v1/jugadores        -> 200
 *   GET    /api/v1/jugadores/{id}   -> 200 | 404
 *   POST   /api/v1/jugadores        -> 201 + Location | 400 | 409
 *   PUT    /api/v1/jugadores/{id}   -> 200 | 400 | 404 | 409
 *   DELETE /api/v1/jugadores/{id}   -> 204 | 404 | 403 (no ADMINISTRADOR)
 * Todas: 401 sin sesión (AuthInterceptor).
 */
@RestController
@RequestMapping("/api/v1/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping
    public List<JugadorResponse> listar() {
        return jugadorService.listar();
    }

    @GetMapping("/{id}")
    public JugadorResponse buscar(@PathVariable Long id) {
        return jugadorService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<JugadorResponse> crear(@Valid @RequestBody JugadorRequest request) {
        JugadorResponse creado = jugadorService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    public JugadorResponse actualizar(@PathVariable Long id, @Valid @RequestBody JugadorRequest request) {
        return jugadorService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        jugadorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
