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
      <form className="card login-card" onSubmit={entrar} noValidate>
        <span className="logo grande">⚽</span>
        <h1>Liga Deportiva Barrial</h1>
        <p className="muted">Inicia sesión para gestionar la inscripción de jugadores.</p>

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
        <p className="muted pequeno">admin / Admin2026 · dirigente / Dirigente2026</p>
      </form>
    </div>
  );
}
