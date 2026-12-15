import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { logout } from "../services/authService";
import { obtenerUsuario } from "../services/sesion";

export default function Layout() {
  const usuario = obtenerUsuario();
  const navigate = useNavigate();

  const salir = async () => {
    await logout().catch(() => {});
    navigate("/login", { replace: true });
  };

  return (
    <div className="layout">
      <header className="topbar">
        <div className="marca">
          <span className="logo">⚽</span>
          <div>
            <strong>Liga Deportiva Barrial</strong>
            <small>Inscripción de jugadores</small>
          </div>
        </div>
        <nav>
          <NavLink to="/equipos">Equipos</NavLink>
          <NavLink to="/jugadores" end>Jugadores</NavLink>
          <NavLink to="/jugadores/nuevo">Inscribir</NavLink>
        </nav>
        <div className="usuario">
          <span className="avatar-usuario">{usuario?.username?.[0]}</span>
          <span>
            {usuario?.username} <span className={`rol ${usuario?.rol}`}>{usuario?.rol}</span>
          </span>
          <button className="btn ghost" onClick={salir}>Cerrar sesión</button>
        </div>
      </header>
      <main className="contenido">
        <Outlet />
      </main>
    </div>
  );
}
