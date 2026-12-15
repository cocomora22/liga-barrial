import { useEffect, useMemo, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { eliminarJugador, listarJugadores } from "../../services/jugadorService";
import { esAdministrador } from "../../services/sesion";
import { mensajeError } from "../../utils/errores";

/** Listado de jugadores con el nombre del equipo (RF2). */
export default function JugadorLista() {
  const admin = esAdministrador();
  const location = useLocation();
  const navigate = useNavigate();
  const [jugadores, setJugadores] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");
  const [aviso, setAviso] = useState(location.state?.mensaje ?? "");
  const [busqueda, setBusqueda] = useState("");

  const cargar = async () => {
    setCargando(true);
    try {
      setJugadores(await listarJugadores());
      setError("");
    } catch (e) {
      setError(mensajeError(e));
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    cargar();
    if (location.state?.mensaje) navigate(location.pathname, { replace: true, state: null });
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const visibles = useMemo(() => {
    const q = busqueda.trim().toLowerCase();
    if (!q) return jugadores;
    return jugadores.filter((j) => `${j.codigo} ${j.nombre} ${j.cedula} ${j.equipoNombre}`.toLowerCase().includes(q));
  }, [jugadores, busqueda]);

  const eliminar = async (j) => {
    if (!window.confirm(`¿Eliminar al jugador ${j.nombre} (${j.codigo})? Esta acción no se puede deshacer.`)) return;
    try {
      await eliminarJugador(j.id);
      setAviso(`Jugador ${j.codigo} eliminado (204 No Content).`);
      setError("");
      await cargar();
    } catch (e) {
      setError(mensajeError(e)); // p. ej. 403 si no es ADMINISTRADOR
    }
  };

  return (
    <section>
      <header className="cabecera">
        <div>
          <span className="etiqueta">GET /api/v1/jugadores</span>
          <h1>Jugadores inscritos</h1>
        </div>
        <Link className="btn primario" to="/jugadores/nuevo">+ Inscribir jugador</Link>
      </header>

      {aviso && <div className="alerta ok" onClick={() => setAviso("")}>{aviso}</div>}
      {error && <div className="alerta">{error}</div>}

      <div className="card">
        <div className="barra">
          <input className="buscar" placeholder="Buscar por código, nombre, cédula o equipo…" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
          <span className="muted pequeno">{visibles.length} de {jugadores.length}</span>
        </div>
        <table>
          <thead>
            <tr>
              <th>Código</th>
              <th>Nombre</th>
              <th>Cédula</th>
              <th>Nacimiento</th>
              <th className="num">Camiseta</th>
              <th>Estado</th>
              <th>Equipo</th>
              <th className="acciones">Acciones</th>
            </tr>
          </thead>
          <tbody>
            {cargando && jugadores.length === 0 ? (
              <tr><td colSpan={8} className="vacio">Cargando…</td></tr>
            ) : visibles.length === 0 ? (
              <tr><td colSpan={8} className="vacio">No hay jugadores para mostrar.</td></tr>
            ) : (
              visibles.map((j) => (
                <tr key={j.id}>
                  <td className="mono">{j.codigo}</td>
                  <td><strong>{j.nombre}</strong></td>
                  <td className="mono">{j.cedula}</td>
                  <td>{j.fechaNacimiento}</td>
                  <td className="num"><span className="camiseta">{j.numeroCamiseta}</span></td>
                  <td><span className={`estado ${j.estado}`}>{j.estado}</span></td>
                  <td>{j.equipoNombre}</td>
                  <td className="acciones">
                    <Link className="btn ghost" to={`/jugadores/${j.id}/editar`}>Editar</Link>
                    {admin && (
                      <button className="btn ghost peligro" onClick={() => eliminar(j)}>Eliminar</button>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
      {!admin && <p className="muted pequeno">Solo el ADMINISTRADOR puede eliminar (el back responde 403 a otros roles).</p>}
    </section>
  );
}
