import { Navigate, Outlet } from "react-router-dom";
import { estaAutenticado } from "../services/sesion";

/** Sin sesión -> /login. (Si la sesión expira, la API responde 401 y el interceptor redirige.) */
export default function AuthGuard() {
  return estaAutenticado() ? <Outlet /> : <Navigate to="/login" replace />;
}
