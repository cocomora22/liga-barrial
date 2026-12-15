import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { listarEquipos } from "../../services/equipoService";
import { mensajeError } from "../../utils/errores";

/** Equipos en tarjetas (GET /api/v1/equipos). Al hacer clic se abre el detalle con sus jugadores. */
export default function EquipoLista() {
  const [equipos, setEquipos] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    listarEquipos()
      .then(setEquipos)
      .catch((e) => setError(mensajeError(e)))
      .finally(() => setCargando(false));
  }, []);

  return (
    <section>
      <header className="cabecera">
        <div>
          <span className="etiqueta">GET /api/v1/equipos</span>
          <h1>Equipos de la liga</h1>
        </div>
        <Link className="btn primario" to="/equipos/nuevo">+ Nuevo equipo</Link>
      </header>

      {error && <div className="alerta">{error}</div>}
      {cargando && <p className="muted">Cargando…</p>}

      <div className="equipos-grid">
        {equipos.map((eq) => {
          const lleno = eq.inscritos >= eq.maxJugadores;
          const porcentaje = Math.min(100, Math.round((eq.inscritos / eq.maxJugadores) * 100));
          return (
            <Link key={eq.id} to={`/equipos/${eq.id}`} className={`equipo-card ${lleno ? "lleno" : ""}`}>
              <div className="equipo-escudo">{eq.nombre.split(" ").map((p) => p[0]).join("").slice(0, 2)}</div>
              <h3>{eq.nombre}</h3>
              <div className="cupo-texto">
                <span><b>{eq.inscritos}</b> / {eq.maxJugadores} jugadores</span>
                {lleno ? <span className="estado SANCIONADO">LLENO</span> : <span className="estado HABILITADO">{eq.maxJugadores - eq.inscritos} cupos</span>}
              </div>
              <div className="cupo-barra"><div style={{ width: `${porcentaje}%` }} /></div>
              <span className="ver-mas">Ver jugadores →</span>
            </Link>
          );
        })}
      </div>
    </section>
  );
}
