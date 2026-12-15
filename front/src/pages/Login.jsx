import { useState } from "react";
import { Navigate, useNavigate, useSearchParams } from "react-router-dom";
import { login } from "../services/authService";
import { estaAutenticado } from "../services/sesion";
import { mensajeError } from "../utils/errores";

export default function Login() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [entrando, setEntrando] = useState(false);

  if (estaAutenticado()) return <Navigate to="/jugadores" replace />;

  const entrar = async (e) => {
    e.preventDefault();
    setError("");
    setEntrando(true);
    try {
      await login(username, password);
      navigate("/jugadores", { replace: true });
    } catch (err) {
      setError(mensajeError(err));
      setPassword("");
    } finally {
      setEntrando(false);
    }
  };

  return (
    <div className="login">
      <aside className="login-hero">
        <div className="cancha" />
        <div className="marca">
          <span className="logo">⚽</span>
          <div>
            <strong>Liga Deportiva Barrial</strong>
            <small>Temporada 2026</small>
          </div>
        </div>
        <div className="hero-texto">
          <h2>Inscribe a tus jugadores <em>sin pasarte del cupo.</em></h2>
          <p>Cada equipo tiene un máximo de jugadores. El sistema lo controla por ti en cada inscripción.</p>
        </div>
        <div className="hero-pie">
          <span><b>REST</b>/api/v1/jugadores</span>
          <span><b>SOAP</b>consultarJugadorPorCodigo</span>
        </div>
      </aside>

      <div className="login-lado">
      <form className="login-card" onSubmit={entrar} noValidate>
        <div>
          <span className="etiqueta">POST /api/v1/auth/login</span>
          <h1>Iniciar sesión</h1>
          <p className="muted">Ingresa con tu usuario de la liga.</p>
        </div>

        {params.get("expirada") && !error && <div className="alerta suave">No hay una sesión activa o expiró.</div>}
        {error && <div className="alerta">{error}</div>}

        <label className="campo">
          <span>Usuario</span>
          <input autoFocus value={username} onChange={(e) => setUsername(e.target.value)} placeholder="admin" />
        </label>
        <label className="campo">
          <span>Contraseña</span>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="••••••••" />
        </label>
        <button className="btn primario" disabled={entrando || !username || !password}>
          {entrando ? "Entrando…" : "Entrar"}
        </button>
        <p className="muted pequeno" style={{ margin: "6px 0 0" }}>Usuarios de prueba (clic para llenar):</p>
        <div className="credenciales">
          <button type="button" onClick={() => { setUsername("admin"); setPassword("Admin2026"); }}>
            <b>admin</b>ADMINISTRADOR
          </button>
          <button type="button" onClick={() => { setUsername("dirigente"); setPassword("Dirigente2026"); }}>
            <b>dirigente</b>DIRIGENTE
          </button>
        </div>
      </form>
      </div>
    </div>
  );
}
