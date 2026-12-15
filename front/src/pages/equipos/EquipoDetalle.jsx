import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { listarEquipos } from "../../services/equipoService";
import { listarJugadores } from "../../services/jugadorService";
import { mensajeError } from "../../utils/errores";

/**
 * Detalle de un equipo con sus jugadores.
 * Reutiliza los endpoints que ya existen (GET /equipos y GET /jugadores) y filtra por equipoId,
 * así no hace falta tocar el back.
 */
export default function EquipoDetalle() {
  const { id } = useParams();
  const [equipo, setEquipo] = useState(null);
  const [jugadores, setJugadores] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    Promise.all([listarEquipos(), listarJugadores()])
      .then(([equipos, todos]) => {
        const eq = equipos.find((e) => String(e.id) === id);
        if (!eq) {
          setError(`No existe el equipo con id ${id}`);
          return;
        }
        setEquipo(eq);
        setJugadores(todos.filter((j) => String(j.equipoId) === id));
      })
      .catch((e) => setError(mensajeError(e)))
      .finally(() => setCargando(false));
  }, [id]);

  if (cargando) return <p className="muted">Cargando…</p>;
  if (error) return (<><Link className="btn" to="/equipos">← Equipos</Link><div className="alerta">{error}</div></>);

  const lleno = equipo.inscritos >= equipo.maxJugadores;
  const porcentaje = Math.min(100, Math.round((equipo.inscritos / equipo.maxJugadores) * 100));
  const iniciales = (nombre) => nombre.split(" ").slice(0, 2).map((p) => p[0]).join("").toUpperCase();

  return (
    <section>
      <Link className="volver" to="/equipos">← Todos los equipos</Link>

      <div className={`equipo-hero ${lleno ? "lleno" : ""}`}>
        <div className="equipo-escudo grande">{equipo.nombre.split(" ").map((p) => p[0]).join("").slice(0, 2)}</div>
        <div className="equipo-hero-info">
          <h1>{equipo.nombre}</h1>
          <div className="cupo-texto">
            <span><b>{equipo.inscritos}</b> de {equipo.maxJugadores} jugadores inscritos</span>
            {lleno ? <span className="estado SANCIONADO">EQUIPO LLENO</span> : <span className="estado HABILITADO">{equipo.maxJugadores - equipo.inscritos} cupos libres</span>}
          </div>
          <div className="cupo-barra"><div style={{ width: `${porcentaje}%` }} /></div>
        </div>
        {/* Si el equipo está lleno se puede intentar igual: así se demuestra el 409 del back */}
        <Link className="btn primario" to={`/jugadores/nuevo?equipo=${equipo.id}`}>+ Inscribir en este equipo</Link>
      </div>

      <div className="card tabla">
        <div className="tabla-scroll">
          <table>
            <thead>
              <tr>
                <th className="num">Camiseta</th>
                <th>Nombre</th>
                <th>Código</th>
                <th>Cédula</th>
                <th>Nacimiento</th>
                <th>Estado</th>
                <th className="acciones">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {jugadores.length === 0 ? (
                <tr><td colSpan={7} className="vacio">Este equipo todavía no tiene jugadores.</td></tr>
              ) : (
                [...jugadores].sort((a, b) => a.numeroCamiseta - b.numeroCamiseta).map((j) => (
                  <tr key={j.id}>
                    <td className="num"><span className="camiseta">{j.numeroCamiseta}</span></td>
                    <td>
                      <div className="jugador-celda">
                        <span className="avatar">{iniciales(j.nombre)}</span>
                        <strong>{j.nombre}</strong>
                      </div>
                    </td>
                    <td className="mono">{j.codigo}</td>
                    <td className="mono">{j.cedula}</td>
                    <td>{j.fechaNacimiento}</td>
                    <td><span className={`estado ${j.estado}`}>{j.estado}</span></td>
                    <td className="acciones">
                      <Link className="btn ghost" to={`/jugadores/${j.id}/editar`}>Editar</Link>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  );
}
