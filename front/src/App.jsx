import { useEffect, useState } from "react";
import { Navigate, Route, Routes } from "react-router-dom";
import AuthGuard from "./guards/AuthGuard";
import Layout from "./components/Layout";
import Login from "./pages/Login";
import JugadorLista from "./pages/jugadores/JugadorLista";
import JugadorFormulario from "./pages/jugadores/JugadorFormulario";
import EquipoLista from "./pages/equipos/EquipoLista";
import EquipoDetalle from "./pages/equipos/EquipoDetalle";
import EquipoFormulario from "./pages/equipos/EquipoFormulario";
import { usuarioDeLaSesion } from "./services/authService";

/**
 * Rutas:
 *   /login                     pública
 *   /jugadores                 listado          (requiere sesión)
 *   /jugadores/nuevo           crear            (requiere sesión)
 *   /jugadores/:id/editar      editar           (requiere sesión)
 *   /equipos                   equipos en tarjetas
 *   /equipos/:id               jugadores de un equipo
 * Eliminar se ofrece solo al ADMINISTRADOR, pero quien lo impide de verdad es el back (403).
 */
export default function App() {
  // Al abrir o recargar se confirma con el back si la sesión sigue viva (GET /api/v1/auth/me)
  const [verificada, setVerificada] = useState(false);
  useEffect(() => {
    usuarioDeLaSesion()
      .catch(() => {})
      .finally(() => setVerificada(true));
  }, []);

  if (!verificada) return <p className="muted centro">Verificando sesión…</p>;

  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<AuthGuard />}>
        <Route element={<Layout />}>
          <Route path="/jugadores" element={<JugadorLista />} />
          <Route path="/jugadores/nuevo" element={<JugadorFormulario />} />
          <Route path="/jugadores/:id/editar" element={<JugadorFormulario />} />
          <Route path="/equipos" element={<EquipoLista />} />
          <Route path="/equipos/nuevo" element={<EquipoFormulario />} />
          <Route path="/equipos/:id" element={<EquipoDetalle />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/jugadores" replace />} />
    </Routes>
  );
}
